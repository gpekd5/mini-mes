import {request} from "./api.js";

const REFRESH_INTERVAL = 3000;
const charts = {};
// SimulationDataGenerator의 센서 정상 데이터 생성 범위와 동일하게 설정한다.
const sensorFields = [
  {key: "motorCurrent", label: "모터 전류", unit: "A", color: "#2463a9", digits: 2, lsl: 4.5, usl: 5.5},
  {key: "vibration", label: "진동", unit: "mm/s", color: "#168479", digits: 2, lsl: 1.0, usl: 2.0},
  {key: "airPressure", label: "공압", unit: "MPa", color: "#7958b5", digits: 3, lsl: 0.55, usl: 0.65},
  {key: "temperature", label: "온도", unit: "°C", color: "#c67832", digits: 1, lsl: 35.0, usl: 45.0}
];

// Chart.js의 그리기 훅을 이용해 갱신할 때마다 정상 범위와 기준선을 다시 그린다.
const sensorLimitPlugin = {
  id: "sensorLimits",
  beforeDatasetsDraw(chart, args, options) {
    const {ctx, chartArea, scales} = chart;
    const {left, right, top, bottom} = chartArea;
    // Y축의 실제 값을 캔버스 좌표로 변환한다. 화면에서는 위쪽 좌표가 더 작다.
    const upper = scales.y.getPixelForValue(options.usl);
    const lower = scales.y.getPixelForValue(options.lsl);

    ctx.save();
    ctx.fillStyle = "rgba(34, 197, 94, 0.12)";
    ctx.fillRect(left, upper, right - left, lower - upper);

    ctx.strokeStyle = "#c62828";
    ctx.lineWidth = 1.5;
    ctx.setLineDash([5, 4]);
    ctx.beginPath();
    ctx.moveTo(left, upper);
    ctx.lineTo(right, upper);
    ctx.moveTo(left, lower);
    ctx.lineTo(right, lower);
    ctx.stroke();

    ctx.fillStyle = "#c62828";
    ctx.font = "11px sans-serif";
    ctx.textAlign = "right";
    ctx.textBaseline = "bottom";
    ctx.fillText("USL " + options.usl, right - 4, Math.max(top + 12, upper - 3));
    ctx.textBaseline = "top";
    ctx.fillText("LSL " + options.lsl, right - 4, Math.min(bottom - 12, lower + 3));
    ctx.restore();
  }
};
const statusLabels = {
  WAITING: "대기", RUNNING: "가동 중", PAUSED: "일시 중지",
  IDLE: "대기", COMPLETED: "완료", OK: "양품", NG: "불량"
};

let currentPage = "dashboard";
let products = [];
let equipments = [];
let masterLoaded = false;
let editingId = null;
let busy = false;
let refreshPromise = null;
let refreshPending = false;
let analysisRunning = false;
let analysisReadVersion = 0;
let displayedAnalysis = null;

const byId = id => document.getElementById(id);
const formatNumber = value => Number(value).toLocaleString("ko-KR");
const formatDateTime = value => value ? value.replace("T", " ").slice(0, 19) : "—";

// API 문자열은 HTML로 해석하지 않고 textContent로 표시한다.
function element(tag, text, className) {
  const node = document.createElement(tag);
  node.textContent = text;
  if (className) {
    node.className = className;
  }
  return node;
}

function badge(status) {
  return element("span", statusLabels[status] || status, "badge " + status.toLowerCase());
}

function showNotice(message, isError = false) {
  const notice = byId("notice");
  notice.textContent = message;
  notice.classList.toggle("error", isError);
  notice.hidden = !message;
}

// 선택 항목은 실제 API의 ID와 코드를 사용하고 기존 선택값을 유지한다.
function fillSelect(select, items, placeholder) {
  const previous = select.value;
  select.replaceChildren();
  if (placeholder !== undefined) {
    select.add(new Option(placeholder, ""));
  }
  for (const item of items) {
    select.add(new Option(item.code + " · " + item.name, item.id));
  }
  if (items.some(item => String(item.id) === previous)) {
    select.value = previous;
  }
}

async function loadMasterData() {
  [products, equipments] = await Promise.all([
    request("/products"), request("/equipments")
  ]);
  fillSelect(byId("productId"), products, "제품 선택");
  fillSelect(byId("equipmentId"), equipments, "설비 선택");
  fillSelect(byId("productFilter"), products, "전체 제품");
  fillSelect(byId("sensorEquipment"), equipments, equipments.length ? undefined : "등록된 설비 없음");
  masterLoaded = true;
}

async function loadDashboard() {
  const data = await request("/dashboard");
  const summary = data.productionSummaryResponse;

  // Java record의 필드명과 동일한 producedQuantity로 조회해야 한다.
  byId("producedQuantity").textContent = formatNumber(summary.producedQuantity);
  byId("targetTotal").textContent = formatNumber(summary.targetQuantity);
  byId("okQuantity").textContent = formatNumber(summary.okQuantity);
  byId("ngQuantity").textContent = formatNumber(summary.ngQuantity);
  byId("achievementRate").textContent = summary.achievementRate.toFixed(1);
  byId("defectRate").textContent = summary.defectRate.toFixed(1);
  byId("achievementProgress").value = summary.achievementRate;
  byId("summaryDate").textContent = summary.date;

  const cards = byId("equipmentCards");
  cards.replaceChildren();
  byId("equipmentCount").textContent =
    `가동 ${data.equipments.filter(item => item.status === "RUNNING").length} / 전체 ${data.equipments.length}대`;

  for (const equipment of data.equipments) {
    const card = element("article", "", "card equipment-card");
    const info = document.createElement("div");
    info.append(element("h3", equipment.code), element("p", equipment.name, "muted"));
    card.append(info, badge(equipment.status));
    cards.append(card);
  }
  if (!data.equipments.length) {
    cards.append(element("p", "등록된 설비가 없습니다.", "muted"));
  }

  const selected = data.equipments.find(item => String(item.id) === byId("sensorEquipment").value);
  byId("sensorStatus").replaceChildren();
  if (selected) {
    byId("sensorStatus").append(badge(selected.status));
  }
}

// 배열의 각 값으로 테이블 행을 생성한다. 배지도 DOM 요소로 전달할 수 있다.
function appendRow(tbody, values) {
  const row = document.createElement("tr");
  for (const value of values) {
    const cell = document.createElement("td");
    if (value instanceof Node) {
      cell.append(value);
    } else {
      cell.textContent = value;
    }
    row.append(cell);
  }
  tbody.append(row);
}

function emptyTable(tbody, columns, message) {
  tbody.replaceChildren();
  const row = tbody.insertRow();
  const cell = row.insertCell();
  cell.colSpan = columns;
  cell.className = "empty";
  cell.textContent = message;
}

function orderButton(order, label, action, style = "secondary") {
  const button = element("button", label, "button small " + style);
  button.type = "button";
  button.dataset.mutation = "";
  button.disabled = busy;
  button.addEventListener("click", () => action(order.id));
  return button;
}

function orderActions(order) {
  const actions = element("div", "", "actions");
  // 백엔드 상태 전이 규칙에 맞춰 실행 가능한 버튼만 표시한다.
  if (order.status === "WAITING") {
    actions.append(
      orderButton(order, "시작", id => changeStatus(id, "RUNNING"), "primary"),
      orderButton(order, "수정", openEditDialog),
      orderButton(order, "삭제", deleteWorkOrder, "danger")
    );
  } else if (order.status === "RUNNING") {
    actions.append(orderButton(order, "중지", id => changeStatus(id, "PAUSED")));
  } else if (order.status === "PAUSED") {
    actions.append(orderButton(order, "재개", id => changeStatus(id, "RUNNING"), "primary"));
  } else {
    actions.textContent = "—";
  }
  return actions;
}

async function loadWorkOrders() {
  const orders = await request("/work-orders");
  const tbody = byId("orderRows");
  tbody.replaceChildren();
  // 최신 등록 순으로 표시한다. sort()는 배열의 순서를 변경한다.
  orders.sort((a, b) => b.id - a.id);
  for (const order of orders) {
    appendRow(tbody, [
      order.id, order.productCode, order.equipmentCode, formatNumber(order.targetQuantity),
      badge(order.status), formatDateTime(order.createdAt), orderActions(order)
    ]);
  }
  if (!orders.length) {
    emptyTable(tbody, 7, "등록된 작업 지시가 없습니다.");
  }
}

async function loadProductionRecords() {
  const productId = byId("productFilter").value;
  const query = productId ? "?productId=" + encodeURIComponent(productId) : "";
  const records = await request("/production-records" + query);

  // 응답을 기다리는 동안 제품이 변경되면 이전 결과를 표시하지 않는다.
  if (productId !== byId("productFilter").value) {
    return;
  }

  const tbody = byId("recordRows");
  tbody.replaceChildren();
  for (const record of records) {
    appendRow(tbody, [
      record.serialNumber, record.workOrderId, record.productCode, record.equipmentCode,
      record.voltage.toFixed(2), record.current.toFixed(2),
      badge(record.inspectionResult), formatDateTime(record.producedAt)
    ]);
  }
  if (!records.length) {
    emptyTable(tbody, 8, "생산 및 검사 이력이 없습니다.");
  }
}

function updateChart(field, labels, values) {
  const key = field.key;
  // 최초 한 번만 Chart 객체를 생성하고 이후에는 데이터만 변경한다.
  if (!charts[key]) {
    // suggestedMin/Max는 정상 범위 양쪽에 여백을 확보하면서 범위 밖 실제 데이터도 표시한다.
    const padding = (field.usl - field.lsl) * 0.2;
    charts[key] = new Chart(byId(key + "Chart"), {
      type: "line",
      plugins: [sensorLimitPlugin],
      data: {
        labels,
        datasets: [{
          data: values,
          borderColor: field.color,
          borderWidth: 2,
          pointRadius: 0,
          tension: 0
        }]
      },
      options: {
        responsive: true,
        maintainAspectRatio: false,
        animation: false,
        plugins: {
          legend: {display: false},
          sensorLimits: {lsl: field.lsl, usl: field.usl}
        },
        scales: {
          x: {ticks: {maxTicksLimit: 6}, grid: {display: false}},
          y: {
            suggestedMin: field.lsl - padding,
            suggestedMax: field.usl + padding
          }
        }
      }
    });
  } else {
    charts[key].data.labels = labels;
    charts[key].data.datasets[0].data = values;
    charts[key].update();
  }

  // at(-1)은 마지막 배열 요소를 반환한다. 데이터가 없으면 undefined이다.
  const latest = values.at(-1);
  const latestValue = byId(key + "Value");
  latestValue.textContent = latest === undefined ? "—" : latest.toFixed(field.digits);
  // 반올림 전 측정값으로 판정하며 정상 범위 복귀 시 강조 색상을 해제한다.
  latestValue.classList.toggle("out-of-range", latest !== undefined &&
    (latest < field.lsl || latest > field.usl));
}

function clearSensorCharts() {
  for (const field of sensorFields) {
    const latestValue = byId(field.key + "Value");
    latestValue.textContent = "—";
    latestValue.classList.remove("out-of-range");
    const chart = charts[field.key];
    if (chart) {
      chart.data.labels = [];
      chart.data.datasets[0].data = [];
      chart.update();
    }
  }
}

async function loadSensorCharts() {
  const equipmentId = byId("sensorEquipment").value;
  if (!equipmentId) {
    clearSensorCharts();
    byId("sensorMessage").textContent = "조회할 설비가 없습니다.";
    return;
  }
  const sensors = await request("/equipments/" + equipmentId + "/sensors");
  if (equipmentId !== byId("sensorEquipment").value || currentPage !== "monitoring") {
    return;
  }
  if (typeof Chart === "undefined") {
    throw new Error("Chart.js를 불러오지 못했습니다. 네트워크 연결을 확인하세요.");
  }

  // 센서 API는 측정 시간 오름차순으로 응답한다. map()으로 X축과 Y축을 구성한다.
  const labels = sensors.map(sensor => formatDateTime(sensor.measuredAt).slice(5));
  for (const field of sensorFields) {
    updateChart(field, labels, sensors.map(sensor => sensor[field.key]));
  }
  byId("sensorMessage").textContent = sensors.length
    ? "최근 측정 " + formatDateTime(sensors.at(-1).measuredAt) + " · " + sensors.length + "건"
    : "측정 데이터가 없습니다.";
}

function setBusy(value) {
  busy = value;
  for (const button of document.querySelectorAll("[data-mutation]")) {
    button.disabled = value;
  }
  byId("saveButton").disabled = value;
  byId("cancelButton").disabled = value;
}

function openCreateDialog() {
  if (busy) {
    return;
  }
  if (!masterLoaded || !products.length || !equipments.length) {
    showNotice("등록 가능한 제품과 설비를 먼저 조회해야 합니다.", true);
    return;
  }
  editingId = null;
  byId("orderForm").reset();
  byId("dialogTitle").textContent = "작업 지시 등록";
  byId("orderMessage").textContent = "";
  byId("orderDialog").showModal();
}

async function openEditDialog(id) {
  if (busy) {
    return;
  }
  setBusy(true);
  try {
    await refreshPromise;
    if (!masterLoaded) {
      await loadMasterData();
    }
    const order = await request("/work-orders/" + id);
    if (order.status !== "WAITING") {
      throw new Error("대기 상태의 작업 지시만 수정할 수 있습니다.");
    }
    editingId = id;
    byId("dialogTitle").textContent = "작업 지시 수정";
    byId("productId").value = order.productId;
    byId("equipmentId").value = order.equipmentId;
    byId("targetQuantity").value = order.targetQuantity;
    byId("orderMessage").textContent = "";
    byId("orderDialog").showModal();
  } catch (error) {
    showNotice(error.message, true);
  } finally {
    setBusy(false);
    refresh();
  }
}

// 저장·삭제·상태 변경·생성 요청이 진행 중일 때 추가 요청을 차단한다.
// 이전 조회가 끝난 뒤 변경을 실행해 오래된 조회 결과가 최신 상태를 덮지 않도록 한다.
async function mutate(action, successMessage, onError = error => showNotice(error.message, true)) {
  if (busy) {
    return;
  }
  setBusy(true);
  showNotice("");
  try {
    await refreshPromise;
    await action();
    showNotice(successMessage);
  } catch (error) {
    onError(error);
  } finally {
    setBusy(false);
    refresh();
  }
}

async function saveWorkOrder(event) {
  event.preventDefault();
  const body = {
    productId: Number(byId("productId").value),
    equipmentId: Number(byId("equipmentId").value),
    targetQuantity: Number(byId("targetQuantity").value)
  };
  const id = editingId;
  await mutate(async () => {
    byId("orderMessage").textContent = "";
    await request(id === null ? "/work-orders" : "/work-orders/" + id,
      id === null ? "POST" : "PUT", body);
    byId("orderDialog").close();
  }, id === null ? "작업 지시를 등록했습니다." : "작업 지시를 수정했습니다.",
  error => { byId("orderMessage").textContent = error.message; });
}

function deleteWorkOrder(id) {
  if (!busy && confirm("작업 지시 #" + id + "를 삭제하시겠습니까?")) {
    mutate(() => request("/work-orders/" + id, "DELETE"), "작업 지시를 삭제했습니다.");
  }
}

function changeStatus(id, status) {
  mutate(() => request("/work-orders/" + id + "/status", "PATCH", {status}),
    "작업 지시 상태를 변경했습니다.");
}

function generateHistory() {
  if (!busy && confirm("최근 7일의 과거 생산 및 센서 데이터를 생성하시겠습니까?")) {
    mutate(async () => {
      showNotice("과거 데이터를 생성하고 있습니다. 잠시 기다려 주세요.");
      await request("/simulations/history", "POST");
    }, "과거 데이터 생성이 완료되었습니다.");
  }
}

const trendLabels = {INCREASING: "증가", DECREASING: "감소", FLAT: "유지"};
const formatRate = value => value == null ? "—" : value.toFixed(2);
const anomalyLabel = value => value ? "이상" : "정상";

function formatEventCount(period) {
  return period.rawEventCount || period.observedHours > 0 ? period.rawEventCount : "—";
}

function appendAnalysisRow(body, cells) {
  const row = document.createElement("tr");
  row.append(...cells.map(value => element("td", value)));
  body.append(row);
}

function renderAnalysis(snapshot, equipmentId) {
  const content = byId("analysisContent");
  if (!snapshot) {
    displayedAnalysis = null;
    content.hidden = true;
    byId("analysisMessage").textContent = "저장된 분석 결과가 없습니다.";
    return;
  }

  const displayKey = equipmentId + ":" + snapshot.analyzedAt;
  if (displayKey === displayedAnalysis) {
    return;
  }
  displayedAnalysis = displayKey;
  const result = snapshot.result;
  byId("analysisMessage").textContent = formatDateTime(snapshot.analyzedAt)
    + " · " + formatNumber(result.sampleCount) + "건 분석"
    + (result.sampleCount > result.anomalies.length ? " · 최근 판정 " + result.anomalies.length + "건 표시" : "");
  const {rule, ml} = result.comparison;
  byId("analysisComparison").textContent =
    `실제 이상 ${rule.truePositive + rule.falseNegative}건 · 규칙 이상 ${rule.truePositive + rule.falsePositive}건`
    + ` (오탐 ${rule.falsePositive}, 미탐 ${rule.falseNegative}) · ML 이상 ${ml.truePositive + ml.falsePositive}건`
    + ` (오탐 ${ml.falsePositive}, 미탐 ${ml.falseNegative})`;

  const conditionRows = byId("conditionRows");
  conditionRows.replaceChildren();
  for (const field of sensorFields) {
    const {trend, frequency} = result.conditions[field.key];
    const {recent, previous, increasePercent} = frequency;
    const slope = trend.direction
      ? `${trendLabels[trend.direction]} · ${trend.slopePerDay.toFixed(field.digits + 2)} ${field.unit}/일 · R² ${trend.rSquared.toFixed(2)}`
      : "관측일 부족";
    const forecast = trend.estimatedAt
      ? `${formatDateTime(trend.estimatedAt)} · ${trend.estimatedLimit === "LOWER" ? "하한" : "상한"}`
      : "—";
    appendAnalysisRow(conditionRows, [
      field.label, slope, forecast,
      `${formatEventCount(recent)} / ${formatEventCount(previous)}`,
      `${formatRate(recent.eventsPerHour)} / ${formatRate(previous.eventsPerHour)}`,
      increasePercent == null ? "—" : `${increasePercent.toFixed(1)}%`
    ]);
  }

  const anomalyRows = byId("anomalyRows");
  anomalyRows.replaceChildren();
  for (const anomaly of result.anomalies.slice().reverse()) {
    const ruleSensors = sensorFields.filter(field => anomaly.ruleSensors.includes(field.key)).map(field => field.label);
    appendAnalysisRow(anomalyRows, [
      anomaly.sensorDataId, formatDateTime(anomaly.measuredAt), anomalyLabel(anomaly.actualAnomaly),
      ruleSensors.length ? `이상 (${ruleSensors.join(", ")})` : anomalyLabel(anomaly.ruleAnomaly),
      anomalyLabel(anomaly.mlAnomaly), anomaly.anomalyScore.toFixed(4)
    ]);
  }
  content.hidden = false;
}

async function loadLatestAnalysis() {
  const equipmentId = byId("sensorEquipment").value;
  byId("analyzeButton").disabled = !equipmentId || analysisRunning;
  if (!equipmentId) {
    return;
  }
  const version = ++analysisReadVersion;
  const snapshot = await request("/analyses?equipmentId=" + equipmentId);
  // 이전 설비의 조회나 이전 요청이 늦게 끝나도 현재 화면을 덮어쓰지 않는다.
  if (version === analysisReadVersion && currentPage === "monitoring" && equipmentId === byId("sensorEquipment").value) {
    renderAnalysis(snapshot, equipmentId);
  }
}

async function analyzeEquipment() {
  const equipmentId = byId("sensorEquipment").value;
  if (!equipmentId || analysisRunning) {
    return;
  }

  analysisRunning = true;
  byId("analyzeButton").disabled = true;
  const message = byId("manualAnalysisMessage");
  message.hidden = false;
  message.textContent = "분석 중입니다.";
  try {
    await request("/analyses", "POST", {equipmentId: Number(equipmentId)});
    if (equipmentId === byId("sensorEquipment").value) {
      message.textContent = "분석 결과가 저장되었습니다.";
      await loadLatestAnalysis();
    }
  } catch (error) {
    if (equipmentId === byId("sensorEquipment").value) {
      message.textContent = error.message;
    }
  } finally {
    analysisRunning = false;
    byId("analyzeButton").disabled = !byId("sensorEquipment").value;
  }
}

// allSettled()를 사용하면 한 API가 실패해도 다른 화면 데이터는 갱신할 수 있다.
async function refreshPage() {
  const errors = [];
  if (!masterLoaded) {
    // 선택 목록 조회를 완료한 후 해당 목록을 사용하는 화면을 조회한다.
    try {
      await loadMasterData();
    } catch (error) {
      errors.push(error.message);
    }
  }
  const jobs = [loadDashboard()];
  if (currentPage === "production") {
    jobs.push(loadWorkOrders(), loadProductionRecords());
  } else if (currentPage === "monitoring") {
    jobs.push(loadSensorCharts(), loadLatestAnalysis());
  }

  const results = await Promise.allSettled(jobs);
  for (const result of results) {
    if (result.status === "rejected") {
      errors.push(result.reason.message);
    }
  }
  const errorBox = byId("refreshError");
  errorBox.hidden = errors.length === 0;
  errorBox.textContent = errors.join(" / ");
  byId("refreshStatus").textContent = errors.length
    ? "일부 데이터 조회 실패 · 3초 후 재시도"
    : "자동 갱신 · " + new Date().toLocaleTimeString("ko-KR");
}

// setInterval은 async 함수 완료를 기다리지 않는다. 진행 중인 조회는 공유하고,
// 화면/필터 변경 시 현재 조회가 끝난 직후 한 번 더 조회한다.
function refresh(queue = true) {
  if (busy) {
    return;
  }
  if (refreshPromise) {
    refreshPending ||= queue;
    return refreshPromise;
  }
  refreshPromise = (async () => {
    do {
      refreshPending = false;
      await refreshPage();
    } while (refreshPending && !busy);
  })().finally(() => {
    refreshPromise = null;
  });
  return refreshPromise;
}

function showPage(button) {
  currentPage = button.dataset.page;
  for (const page of document.querySelectorAll(".page")) {
    page.hidden = page.id !== currentPage;
  }
  for (const navButton of document.querySelectorAll(".nav-button")) {
    const active = navButton === button;
    navButton.classList.toggle("active", active);
    if (active) {
      navButton.setAttribute("aria-current", "page");
    } else {
      navButton.removeAttribute("aria-current");
    }
  }
  byId("pageTitle").textContent = button.textContent;
  refresh();
}

for (const button of document.querySelectorAll(".nav-button")) {
  button.addEventListener("click", () => showPage(button));
}
byId("refreshButton").addEventListener("click", () => refresh());
byId("createButton").addEventListener("click", openCreateDialog);
byId("orderForm").addEventListener("submit", saveWorkOrder);
byId("cancelButton").addEventListener("click", () => byId("orderDialog").close());
byId("orderDialog").addEventListener("cancel", event => {
  if (busy) {
    event.preventDefault();
  }
});
byId("historyButton").addEventListener("click", generateHistory);
byId("productFilter").addEventListener("change", () => {
  emptyTable(byId("recordRows"), 8, "조회 중");
  refresh();
});
byId("analyzeButton").addEventListener("click", analyzeEquipment);
byId("sensorEquipment").addEventListener("change", () => {
  analysisReadVersion++;
  displayedAnalysis = null;
  byId("analysisContent").hidden = true;
  byId("analysisMessage").textContent = "최근 분석 조회 중";
  byId("manualAnalysisMessage").hidden = true;
  clearSensorCharts();
  byId("sensorStatus").replaceChildren();
  byId("sensorMessage").textContent = "조회 중";
  refresh();
});

refresh();
setInterval(() => refresh(false), REFRESH_INTERVAL);
