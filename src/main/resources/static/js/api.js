// 공통 API 응답의 data만 반환하여 화면에서 응답 구조를 반복 처리하지 않는다.
export async function request(path, method = "GET", body) {
  const options = {method};

  if (body !== undefined) {
    options.headers = {"Content-Type": "application/json"};
    options.body = JSON.stringify(body);
  }

  const response = await fetch("/api/v1" + path, options);

  // DELETE 성공 응답(204)은 본문이 없으므로 JSON 파싱을 생략한다.
  if (response.status === 204) {
    return null;
  }

  const result = await response.json().catch(() => null);

  if (!response.ok || !result?.success) {
    throw new Error(result?.message || `API 요청 실패 (HTTP ${response.status})`);
  }

  return result.data;
}
