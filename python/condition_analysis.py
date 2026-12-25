from collections import defaultdict
from datetime import datetime, time, timedelta
from statistics import median

from sklearn.linear_model import LinearRegression

RECENT_DAYS = 7
MIN_VALID_DAYS = 5
MIN_R_SQUARED = 0.7
MAX_FORECAST_DAYS = 14
COMPARISON_BUCKET_SECONDS = 10


def analyze_condition(history, as_of, limits, outside_limits):
    today = as_of.date()
    recent_start = today - timedelta(days=RECENT_DAYS - 1)
    previous_start = recent_start - timedelta(days=RECENT_DAYS)
    start = datetime.combine(previous_start, time.min)
    observations = sorted(
        ((datetime.fromisoformat(sample["measuredAt"]), sample) for sample in history),
        key=lambda observation: observation[0],
    )
    observations = [(timestamp, sample) for timestamp, sample in observations if start <= timestamp <= as_of]

    daily = defaultdict(list)
    for timestamp, sample in observations:
        if timestamp.date() >= recent_start:
            daily[timestamp.date()].append((timestamp, sample))

    exposure, raw_events, daily_events = count_events(observations, as_of, limits, outside_limits)
    return {
        sensor: {
            "trend": fit_trend(daily, sensor, sensor_limits, as_of),
            "frequency": compare_frequency(exposure, raw_events[sensor], daily_events[sensor], previous_start),
        }
        for sensor, sensor_limits in limits.items()
    }


def fit_trend(daily, sensor, limits, as_of):
    daily_medians = []
    for day, observations in daily.items():
        start = datetime.combine(day, time.min)
        timestamp = start + timedelta(seconds=median(
            (measured_at - start).total_seconds() for measured_at, _ in observations
        ))
        daily_medians.append((timestamp, median(sample[sensor] for _, sample in observations)))

    result = {
        "dailyMedians": [{"date": timestamp.date().isoformat(), "value": value}
                         for timestamp, value in daily_medians],
        "slopePerDay": None, "rSquared": None, "direction": None,
        "estimatedLimit": None, "estimatedAt": None,
    }
    if len(daily_medians) < 2:
        return result

    first = daily_medians[0][0]
    # 관측이 빠진 날도 포함한 실제 경과 시간으로 일별 회귀를 수행한다.
    elapsed = [[(timestamp - first).total_seconds() / 86400] for timestamp, _ in daily_medians]
    values = [value for _, value in daily_medians]
    regression = LinearRegression().fit(elapsed, values)
    slope = float(regression.coef_[0])
    r_squared = float(regression.score(elapsed, values))
    direction = "INCREASING" if slope > 1e-12 else "DECREASING" if slope < -1e-12 else "FLAT"
    result.update(slopePerDay=slope, rSquared=r_squared, direction=direction)

    if len(values) < MIN_VALID_DAYS or r_squared < MIN_R_SQUARED or direction == "FLAT":
        return result

    # 현재 측정값이 허용 범위 안에 있을 때만 마지막 일별 중앙값에서 도달 시점을 추정한다.
    last_time, last_median = daily_medians[-1]
    latest_sample = daily[last_time.date()][-1][1][sensor]
    lower, upper = limits
    if not (lower < last_median < upper and lower < latest_sample < upper):
        return result

    limit = lower if direction == "DECREASING" else upper
    days_to_limit = (limit - last_median) / slope
    if days_to_limit <= 0 or days_to_limit > MAX_FORECAST_DAYS:
        return result
    estimated_at = last_time + timedelta(days=days_to_limit)
    if estimated_at > as_of:
        result.update(estimatedLimit="LOWER" if direction == "DECREASING" else "UPPER",
                      estimatedAt=estimated_at.isoformat(timespec="seconds"))
    return result


def count_events(observations, as_of, limits, outside_limits):
    exposure = defaultdict(float)
    raw_events = {sensor: defaultdict(int) for sensor in limits}
    events = {sensor: defaultdict(int) for sensor in limits}
    gaps = [(end[0] - start[0]).total_seconds() for start, end in zip(observations, observations[1:])]
    cadences = []
    for index in range(len(observations)):
        nearby = gaps[max(0, index - 1):index + 1]
        # 인접한 1초 표본이 있으면 실시간 구간으로 보고, 약 10초 간격은 과거 구간으로 본다.
        if any(0 < gap <= 1.5 for gap in nearby):
            cadences.append(1)
        elif any(7.5 <= gap <= 15 for gap in nearby):
            cadences.append(10)
        else:
            cadences.append(1)

    buckets = {}
    segment = 0
    previous_raw_hits = set()
    for index, (timestamp, sample) in enumerate(observations):
        if index and gaps[index - 1] > 1.5 * min(cadences[index - 1], cadences[index]):
            segment += 1
            previous_raw_hits = set()
        midnight = datetime.combine(timestamp.date(), time.min)
        bucket = int((timestamp - midnight).total_seconds()) // COMPARISON_BUCKET_SECONDS
        raw_hits = {sensor for sensor, bounds in limits.items() if outside_limits(sample[sensor], bounds)}
        for sensor in raw_hits - previous_raw_hits:
            raw_events[sensor][timestamp.date()] += 1
        previous_raw_hits = raw_hits
        # 같은 10초 구간의 경계 위반을 보존해 짧은 이상이 평균에 묻히지 않게 한다.
        buckets.setdefault((segment, midnight, bucket), set()).update(raw_hits)

        # 관측되지 않은 구간은 분모에 포함하지 않고, 자정을 지나는 시간은 두 날짜에 나눈다.
        end = min(timestamp + timedelta(seconds=cadences[index]), as_of)
        if index < len(gaps):
            end = min(end, observations[index + 1][0])
            if gaps[index] <= 1.5 * min(cadences[index], cadences[index + 1]):
                end = min(observations[index + 1][0], as_of)
        next_midnight = midnight + timedelta(days=1)
        exposure[timestamp.date()] += (min(end, next_midnight) - timestamp).total_seconds()
        if end > next_midnight:
            exposure[next_midnight.date()] += (end - next_midnight).total_seconds()

    previous_segment = None
    previous_hits = set()
    for (segment, midnight, _), hits in buckets.items():
        if segment != previous_segment:
            previous_hits = set()
        for sensor in hits - previous_hits:
            events[sensor][midnight.date()] += 1
        previous_segment, previous_hits = segment, hits
    return exposure, raw_events, events


def compare_frequency(exposure, raw_events, events, previous_start):
    daily = []
    for offset in range(RECENT_DAYS * 2):
        day = previous_start + timedelta(days=offset)
        hours = exposure.get(day, 0) / 3600
        count = events.get(day, 0)
        daily.append({"date": day.isoformat(), "rawEventCount": raw_events.get(day, 0), "eventCount": count,
                      "observedHours": hours, "eventsPerHour": count / hours if hours > 0 else None})

    def summarize(days):
        hours = sum(day["observedHours"] for day in days)
        count = sum(day["eventCount"] for day in days)
        return {"rawEventCount": sum(day["rawEventCount"] for day in days), "eventCount": count,
                "observedHours": hours, "eventsPerHour": count / hours if hours > 0 else None}

    previous = summarize(daily[:RECENT_DAYS])
    recent = summarize(daily[RECENT_DAYS:])
    baseline, current = previous["eventsPerHour"], recent["eventsPerHour"]
    return {
        "daily": daily, "recent": recent, "previous": previous,
        "increasePercent": (current - baseline) / baseline * 100 if baseline and current is not None else None,
    }
