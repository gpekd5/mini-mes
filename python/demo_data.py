import argparse
import json
from datetime import datetime, timedelta
from pathlib import Path
from random import Random


def sample(identifier, timestamp, random, pressure=None, vibration_spike=False):
    return {
        "sensorDataId": identifier,
        "measuredAt": timestamp.isoformat(timespec="seconds"),
        "motorCurrent": round(random.uniform(4.5, 5.5), 4),
        "vibration": round(random.uniform(2.6, 3.1) if vibration_spike else random.uniform(1.0, 2.0), 4),
        "airPressure": round(random.uniform(0.55, 0.65) if pressure is None
                             else pressure + random.uniform(-0.001, 0.001), 5),
        "temperature": round(random.uniform(35.0, 45.0), 4),
        "actualAnomaly": vibration_spike,
    }


def generate(output):
    output.mkdir(parents=True, exist_ok=True)
    # 합성 파일만 생성한다. 기존 시뮬레이션이나 DB에 연결하지 않는다.
    random = Random(42)
    now = datetime.now().replace(second=0, microsecond=0)
    start_of_latest_session = now - timedelta(minutes=30)
    if start_of_latest_session.date() != now.date():
        start_of_latest_session = start_of_latest_session.replace(hour=9, minute=0)
    training_start = start_of_latest_session - timedelta(days=30)
    evaluation_random = Random(23)
    labeled = [
        sample(index + 1, training_start + timedelta(seconds=10 * index),
               random if index < 1600 else evaluation_random,
               vibration_spike=index >= 1600 and index % 11 == 0)
        for index in range(2000)
    ]
    (output / "training.json").write_text(json.dumps(labeled), encoding="utf-8")

    for equipment_id in (1, 2, 3):
        history = []
        for day in range(14):
            start = start_of_latest_session - timedelta(days=13 - day)
            interval = 1 if day == 13 else 10
            for seconds in range(0, 1800, interval):
                pressure = 0.635 - 0.011 * (day - 7) if equipment_id == 1 and day >= 7 else 0.61
                # 이전 7일 1회/일, 최근 7일 2회부터 8회/일까지 서로 떨어진 순간 이상을 넣는다.
                spike_count = max(1, day - 5)
                if day == 13:
                    spike = seconds in range(1740, 1750) or (seconds // 210 < spike_count - 1 and seconds % 210 < 10)
                else:
                    spike = seconds // 210 < spike_count and seconds % 210 < 10
                spike = equipment_id == 2 and spike
                history.append(sample(len(history) + 1, start + timedelta(seconds=seconds),
                                      random, pressure, spike))
        payload = {
            "equipmentId": equipment_id,
            "asOf": (start_of_latest_session + timedelta(minutes=30)).isoformat(timespec="seconds"),
            "samples": history[-100:],
            "historySamples": history,
        }
        (output / f"EQ-{equipment_id:02}.json").write_text(json.dumps(payload), encoding="utf-8")


if __name__ == "__main__":
    parser = argparse.ArgumentParser()
    parser.add_argument("--output", type=Path, default=Path(__file__).resolve().parent / "data")
    generate(parser.parse_args().output)
