import { useState } from 'react';
import { api, ApiError } from '../api/client';
import { Toast } from '../components/Toast';

function today() {
  return new Date().toISOString().slice(0, 10);
}

export function NavPage() {
  const [baseDate, setBaseDate] = useState(today());
  const [loadedCount, setLoadedCount] = useState<number | null>(null);
  const [fixedCount, setFixedCount] = useState<number | null>(null);
  const [loading, setLoading] = useState<'load' | 'fix' | null>(null);
  const [toast, setToast] = useState<{ message: string; kind: 'success' | 'error' } | null>(null);

  function showToast(message: string, kind: 'success' | 'error') {
    setToast({ message, kind });
    setTimeout(() => setToast(null), 3000);
  }

  async function handleLoad() {
    setLoading('load');
    try {
      const res = await api.post<{ loaded: number }>('/api/navs/load', undefined, { baseDate });
      setLoadedCount(res.loaded);
      showToast(`${res.loaded}건 적재 완료`, 'success');
    } catch (err) {
      showToast(err instanceof ApiError ? err.message : '기준가 적재에 실패했습니다.', 'error');
    } finally {
      setLoading(null);
    }
  }

  async function handleFix() {
    setLoading('fix');
    try {
      const res = await api.post<{ fixed: number }>('/api/navs/fix', undefined, { baseDate });
      setFixedCount(res.fixed);
      showToast(`${res.fixed}건 확정 완료`, 'success');
    } catch (err) {
      showToast(err instanceof ApiError ? err.message : '기준가 확정에 실패했습니다.', 'error');
    } finally {
      setLoading(null);
    }
  }

  return (
    <div>
      <div className="topbar">
        <div>
          <h1>기준가 관리</h1>
          <p>NAV_LOAD(적재) → NAV_FIX(확정) — 배치 외 수동 트리거</p>
        </div>
        <div className="topbar-actions">
          <label htmlFor="base-date">기준일</label>
          <input
            id="base-date"
            type="date"
            value={baseDate}
            onChange={(e) => setBaseDate(e.target.value)}
          />
        </div>
      </div>

      <div className="workflow-row">
        <div className="workflow-card">
          <div className="workflow-step-num">1</div>
          <h2>기준가 적재</h2>
          <p>선택한 기준일의 원장 기준가를 시스템으로 적재합니다 (NAV_LOAD).</p>
          <button className="primary" onClick={handleLoad} disabled={loading !== null}>
            {loading === 'load' ? '적재 중…' : '기준가 적재'}
          </button>
        </div>
        <div className="workflow-arrow">→</div>
        <div className="workflow-card">
          <div className="workflow-step-num">2</div>
          <h2>기준가 확정</h2>
          <p>적재된 기준가를 검증하고 확정하여 주문 정산에 반영합니다 (NAV_FIX).</p>
          <button className="primary" onClick={handleFix} disabled={loading !== null}>
            {loading === 'fix' ? '확정 중…' : '기준가 확정'}
          </button>
        </div>
      </div>

      <div className="kpi-row">
        <div className="kpi-card">
          <div className="label">이번 세션 적재 건수</div>
          <div className="value">{loadedCount ?? '—'}</div>
        </div>
        <div className="kpi-card success">
          <div className="label">이번 세션 확정 건수</div>
          <div className="value">{fixedCount ?? '—'}</div>
        </div>
      </div>

      {toast && <Toast message={toast.message} kind={toast.kind} />}
    </div>
  );
}
