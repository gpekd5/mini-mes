import json
import sys
from datetime import datetime
from statistics import mean, pstdev


def calculate_statistics(values, duration_seconds):
    # 첫 측정값과 마지막 측정값의 초당 변화량
    trend = (
        (values[-1] - values[0]) / duration_seconds
        if duration_seconds > 0 else None
    )

    # pstdev는 조회한 표본 전체를 대상으로 모집단 표준편차를 계산한다.
    return {
        "mean": mean(values),
        "standardDeviation": pstdev(values),
        "trendPerSecond": trend
    }


def analyze(payload):
    samples = payload["samples"]

    if not samples:
        raise ValueError("No sensor data")

    # Java에서 시간순으로 전달하므로 첫 시각과 마지막 시각의 실제 차이를 사용한다.
    start = datetime.fromisoformat(samples[0]["measuredAt"])
    end = datetime.fromisoformat(samples[-1]["measuredAt"])

    duration_seconds = (end - start).total_seconds()

    result = {
        "equipmentId": payload["equipmentId"],
        "sampleCount": len(samples),
        "durationSeconds": duration_seconds
    }

    # 분석할 센서 종류
    for key in ("motorCurrent", "vibration", "airPressure", "temperature"):

        # 해당 센서의 모든 측정값을 리스트로 추출
        values = [sample[key] for sample in samples]

        result[key] = calculate_statistics(values, duration_seconds)

    return result


# 현재 파일이 직접 실행될 때만 동작
if __name__ == "__main__":
    payload = json.load(sys.stdin)
    result = analyze(payload)
    print(json.dumps(result, allow_nan=False))  # 분석 결과 JSON 출력
