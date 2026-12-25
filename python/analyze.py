import json
import os
import sys
from datetime import datetime
from pathlib import Path
from statistics import mean, pstdev

from joblib import load

from condition_analysis import analyze_condition

SENSOR_LIMITS = {
    "motorCurrent": (4.5, 5.5),
    "vibration": (1.0, 2.0),
    "airPressure": (0.55, 0.65),
    "temperature": (35.0, 45.0),
}
MODEL_PATH = Path(os.environ.get(
    "ANALYSIS_MODEL_PATH", Path(__file__).resolve().parent / "models" / "isolation_forest.joblib"
))


def outside_limits(value, limits):
    lower, upper = limits
    return value < lower or value > upper


def feature_rows(samples):
    # ID, 측정 시각과 가상 정답은 모델 입력에서 제외한다.
    return [[sample[sensor] for sensor in SENSOR_LIMITS] for sample in samples]


def detect(samples, model):
    # Isolation Forest에서 정상일수록 큰 결정값의 부호를 바꿔 높은 점수가 이상을 뜻하게 한다.
    scores = -model.decision_function(feature_rows(samples))
    results = []
    for sample, score in zip(samples, scores):
        rule_sensors = [sensor for sensor, limits in SENSOR_LIMITS.items()
                        if outside_limits(sample[sensor], limits)]
        results.append({
            "sensorDataId": sample["sensorDataId"],
            "measuredAt": sample["measuredAt"],
            "actualAnomaly": sample["actualAnomaly"],
            "ruleAnomaly": bool(rule_sensors),
            "ruleSensors": rule_sensors,
            "mlAnomaly": bool(score > 0),
            "anomalyScore": float(score),
        })
    return results


def compare(results):
    summary = {}
    for method in ("rule", "ml"):
        counts = {"truePositive": 0, "trueNegative": 0, "falsePositive": 0, "falseNegative": 0}
        for result in results:
            predicted = result[f"{method}Anomaly"]
            if result["actualAnomaly"]:
                counts["truePositive" if predicted else "falseNegative"] += 1
            else:
                counts["falsePositive" if predicted else "trueNegative"] += 1
        summary[method] = counts
    return summary


def calculate_statistics(values, duration_seconds):
    return {
        "mean": mean(values),
        "standardDeviation": pstdev(values),
        "trendPerSecond": (values[-1] - values[0]) / duration_seconds if duration_seconds > 0 else None,
    }


def analyze(payload, model):
    samples = sorted(payload["samples"], key=lambda sample: datetime.fromisoformat(sample["measuredAt"]))
    if not samples:
        raise ValueError("No sensor data")

    start = datetime.fromisoformat(samples[0]["measuredAt"])
    end = datetime.fromisoformat(samples[-1]["measuredAt"])
    duration_seconds = (end - start).total_seconds()
    as_of = datetime.fromisoformat(payload.get("asOf", samples[-1]["measuredAt"]))
    anomalies = detect(samples, model)
    result = {
        "equipmentId": payload["equipmentId"],
        "sampleCount": len(samples),
        "durationSeconds": duration_seconds,
        "anomalies": anomalies,
        "comparison": compare(anomalies),
        "conditions": analyze_condition(payload["historySamples"], as_of, SENSOR_LIMITS, outside_limits),
    }
    for sensor in SENSOR_LIMITS:
        result[sensor] = calculate_statistics([sample[sensor] for sample in samples], duration_seconds)
    return result


if __name__ == "__main__":
    payload = json.load(sys.stdin)
    print(json.dumps(analyze(payload, load(MODEL_PATH)), allow_nan=False))
