import argparse
import json
from datetime import datetime
from pathlib import Path
from tempfile import NamedTemporaryFile

from joblib import dump
from sklearn.ensemble import IsolationForest

from analyze import MODEL_PATH, compare, detect, feature_rows


def train(samples, model_path):
    dated = sorted(((datetime.fromisoformat(sample["measuredAt"]), sample) for sample in samples),
                   key=lambda item: item[0])
    if len(dated) < 2:
        raise ValueError("At least two timestamped samples are required")

    # 같은 시각의 데이터는 한쪽에만 속하도록 평가 시작 시각으로 분리한다.
    cutoff = dated[int(len(dated) * 0.8)][0]
    normal = [sample for measured_at, sample in dated
              if measured_at < cutoff and sample["actualAnomaly"] is False]
    evaluation = [sample for measured_at, sample in dated if measured_at >= cutoff]
    if len(normal) < 2:
        raise ValueError("At least two labeled normal samples are required before the evaluation cutoff")

    # 정상 학습 표본의 점수 분포로 초기 경계(상위 5%)를 정한다.
    model = IsolationForest(contamination=0.05, random_state=42)
    model.fit(feature_rows(normal))

    # 추론 중인 프로세스는 이전 파일 또는 완전히 저장된 새 파일만 읽는다.
    model_path.parent.mkdir(parents=True, exist_ok=True)
    with NamedTemporaryFile(dir=model_path.parent, suffix=".joblib", delete=False) as temporary:
        temporary_path = Path(temporary.name)
    try:
        dump(model, temporary_path)
        temporary_path.replace(model_path)
    finally:
        temporary_path.unlink(missing_ok=True)

    return {
        "trainingNormalCount": len(normal),
        "evaluationCount": len(evaluation),
        "evaluationStart": cutoff.isoformat(),
        "comparison": compare(detect(evaluation, model)),
    }


if __name__ == "__main__":
    parser = argparse.ArgumentParser()
    parser.add_argument("samples", type=Path, help="JSON array of labeled sensor samples")
    parser.add_argument("--model", type=Path, default=MODEL_PATH)
    args = parser.parse_args()
    with args.samples.open() as file:
        print(json.dumps(train(json.load(file), args.model), indent=2))
