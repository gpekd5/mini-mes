import unittest
from datetime import date, datetime, timedelta

from analyze import outside_limits
from condition_analysis import count_events, fit_trend

START = datetime(2026, 1, 1, 9)


class ConditionAnalysisTest(unittest.TestCase):
    def test_regression_uses_elapsed_days_and_projects_within_horizon(self):
        daily = {}
        for day in (0, 1, 3, 4, 6):
            timestamp = START + timedelta(days=day)
            daily[timestamp.date()] = [(timestamp, {"airPressure": 0.64 - day * 0.01})]

        trend = fit_trend(daily, "airPressure", (0.55, 0.65), START + timedelta(days=6))
        self.assertAlmostEqual(trend["slopePerDay"], -0.01)
        self.assertEqual(trend["estimatedLimit"], "LOWER")
        self.assertEqual(trend["estimatedAt"], "2026-01-10T09:00:00")

    def test_short_noisy_and_distant_trends_do_not_project(self):
        cases = (
            [0.63, 0.62, 0.61, 0.60],
            [0.61, 0.62, 0.60, 0.62, 0.61],
            [0.63, 0.629, 0.628, 0.627, 0.626],
        )
        for values in cases:
            with self.subTest(values=values):
                daily = {}
                for day, value in enumerate(values):
                    timestamp = START + timedelta(days=day)
                    daily[timestamp.date()] = [(timestamp, {"airPressure": value})]
                trend = fit_trend(daily, "airPressure", (0.55, 0.65), START + timedelta(days=len(values) - 1))
                self.assertIsNone(trend["estimatedAt"])

    def test_continuous_events_merge_and_observation_gaps_split(self):
        historical = [(0, 3), (10, 3), (20, 1.5), (100, 3), (110, 3)]
        live = [(200, 3), (201, 3), (202, 1.5), (203, 3), (204, 1.5), (208, 3), (209, 3)]
        observations = [(START + timedelta(seconds=seconds), {"vibration": value})
                        for seconds, value in historical + live]
        exposure, raw, bucketed = count_events(
            observations, START + timedelta(seconds=220), {"vibration": (1, 2)}, outside_limits
        )
        day = date(2026, 1, 1)
        self.assertEqual(raw["vibration"][day], 5)
        self.assertEqual(bucketed["vibration"][day], 4)
        self.assertEqual(exposure[day], 57)

    def test_event_crossing_midnight_is_counted_once(self):
        start = START.replace(hour=23, minute=59, second=59)
        observations = [(start + timedelta(seconds=offset), {"vibration": 3}) for offset in (0, 1, 2)]
        exposure, raw, bucketed = count_events(
            observations, start + timedelta(seconds=3), {"vibration": (1, 2)}, outside_limits
        )
        self.assertEqual(dict(raw["vibration"]), {start.date(): 1})
        self.assertEqual(dict(bucketed["vibration"]), {start.date(): 1})
        self.assertEqual(list(exposure.values()), [1, 2])


if __name__ == "__main__":
    unittest.main()
