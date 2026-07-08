export function payloadOf(response, fallback = []) {
  return response?.success ? response.data : fallback
}

export async function loadData(request, fallback = []) {
  try {
    return payloadOf(await request(), fallback)
  } catch {
    return fallback
  }
}
