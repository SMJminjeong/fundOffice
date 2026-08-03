import { useEffect, useMemo, useState } from 'react';
import { api, ApiError } from '../api/client';
import type { OrderResponse } from '../api/types';
import { Toast } from '../components/Toast';

const STATUS_OPTIONS = [
  { value: '', label: '전체' },
  { value: 'RECEIVED', label: '접수' },
  { value: 'EXECUTED', label: '체결' },
  { value: 'SETTLED', label: '정산완료' },
  { value: 'FAILED', label: '처리실패' },
  { value: 'CANCELLED', label: '취소' },
  { value: 'REJECTED', label: '접수거절' },
];

const STATUS_BADGE: Record<string, string> = {
  RECEIVED: 'badge-received',
  EXECUTED: 'badge-executed',
  SETTLED: 'badge-settled',
  FAILED: 'badge-failed',
  CANCELLED: 'badge-default',
  REJECTED: 'badge-failed',
};

function formatAmount(value: number | null) {
  if (value === null || value === undefined) return '—';
  return new Intl.NumberFormat('ko-KR').format(value);
}

function formatDateTime(value: string) {
  return value.replace('T', ' ').slice(0, 16);
}

export function OrdersPage() {
  const [status, setStatus] = useState('');
  const [allOrders, setAllOrders] = useState<OrderResponse[]>([]);
  const [loading, setLoading] = useState(true);
  const [toast, setToast] = useState<{ message: string; kind: 'success' | 'error' } | null>(null);
  const [reprocessTarget, setReprocessTarget] = useState<OrderResponse | null>(null);

  async function loadOrders() {
    setLoading(true);
    try {
      const data = await api.get<OrderResponse[]>('/api/orders');
      setAllOrders(data);
    } catch (err) {
      showToast(err instanceof ApiError ? err.message : '주문 목록을 불러오지 못했습니다.', 'error');
    } finally {
      setLoading(false);
    }
  }

  useEffect(() => {
    loadOrders();
  }, []);

  function showToast(message: string, kind: 'success' | 'error') {
    setToast({ message, kind });
    setTimeout(() => setToast(null), 3000);
  }

  const statusCounts = useMemo(() => {
    const counts: Record<string, number> = {};
    for (const order of allOrders) {
      counts[order.statusCode] = (counts[order.statusCode] ?? 0) + 1;
    }
    return counts;
  }, [allOrders]);

  const orders = useMemo(
    () => (status ? allOrders.filter((o) => o.statusCode === status) : allOrders),
    [allOrders, status]
  );

  const todayReceivedCount = useMemo(() => {
    const today = new Date().toISOString().slice(0, 10);
    return allOrders.filter((o) => o.receivedAt.startsWith(today)).length;
  }, [allOrders]);

  return (
    <div>
      <div className="topbar">
        <div>
          <h1>주문 모니터링</h1>
          <p>상태별 주문 조회 및 실패 건 재처리</p>
        </div>
        <div className="topbar-actions">
          <button onClick={loadOrders} disabled={loading}>{loading ? '불러오는 중…' : '새로고침'}</button>
        </div>
      </div>

      <div className="kpi-row">
        <div className="kpi-card">
          <div className="label">전체 주문</div>
          <div className="value">{allOrders.length}</div>
        </div>
        <div className="kpi-card">
          <div className="label">오늘 접수</div>
          <div className="value">{todayReceivedCount}</div>
        </div>
        <div className="kpi-card success">
          <div className="label">정산완료</div>
          <div className="value">{statusCounts.SETTLED ?? 0}</div>
        </div>
        <div className="kpi-card danger">
          <div className="label">처리실패</div>
          <div className="value">{statusCounts.FAILED ?? 0}</div>
        </div>
      </div>

      <div className="panel">
        <div className="toolbar">
          <div className="segmented">
            {STATUS_OPTIONS.map((opt) => (
              <button
                key={opt.value}
                className={status === opt.value ? 'active' : ''}
                onClick={() => setStatus(opt.value)}
              >
                {opt.label}
                <span className="count">
                  {opt.value ? statusCounts[opt.value] ?? 0 : allOrders.length}
                </span>
              </button>
            ))}
          </div>
        </div>

        {orders.length === 0 && !loading ? (
          <div className="empty-state">조건에 해당하는 주문이 없습니다.</div>
        ) : (
          <div className="table-scroll">
          <table>
            <thead>
              <tr>
                <th>주문번호</th>
                <th>고객</th>
                <th>펀드</th>
                <th>유형</th>
                <th>채널</th>
                <th>금액</th>
                <th>좌수</th>
                <th>기준일</th>
                <th>상태</th>
                <th>접수시각</th>
                <th></th>
              </tr>
            </thead>
            <tbody>
              {orders.map((order) => (
                <tr key={order.orderId}>
                  <td>{order.orderNo}</td>
                  <td>{order.customerName}</td>
                  <td>{order.fundName}</td>
                  <td>{order.orderTypeCode}</td>
                  <td>{order.channelCode}</td>
                  <td>{formatAmount(order.orderAmount)}</td>
                  <td>{formatAmount(order.orderUnits)}</td>
                  <td>{order.baseDate ?? '—'}</td>
                  <td>
                    <span className={`badge ${STATUS_BADGE[order.statusCode] ?? 'badge-default'}`}>
                      {order.statusCode}
                    </span>
                  </td>
                  <td>{formatDateTime(order.receivedAt)}</td>
                  <td>
                    {order.statusCode === 'FAILED' && (
                      <button onClick={() => setReprocessTarget(order)}>재처리</button>
                    )}
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
          </div>
        )}
      </div>

      {reprocessTarget && (
        <ReprocessModal
          order={reprocessTarget}
          onClose={() => setReprocessTarget(null)}
          onSuccess={() => {
            setReprocessTarget(null);
            showToast(`${reprocessTarget.orderNo} 재처리 완료`, 'success');
            loadOrders();
          }}
          onError={(message) => showToast(message, 'error')}
        />
      )}

      {toast && <Toast message={toast.message} kind={toast.kind} />}
    </div>
  );
}

function ReprocessModal({
  order,
  onClose,
  onSuccess,
  onError,
}: {
  order: OrderResponse;
  onClose: () => void;
  onSuccess: () => void;
  onError: (message: string) => void;
}) {
  const [reason, setReason] = useState('');
  const [submitting, setSubmitting] = useState(false);

  async function submit() {
    if (!reason.trim()) return;
    setSubmitting(true);
    try {
      await api.post(`/api/orders/${order.orderId}/reprocess`, { reason });
      onSuccess();
    } catch (err) {
      onError(err instanceof ApiError ? err.message : '재처리에 실패했습니다.');
    } finally {
      setSubmitting(false);
    }
  }

  return (
    <div className="modal-backdrop" onClick={onClose}>
      <div className="modal" onClick={(e) => e.stopPropagation()}>
        <h2>주문 재처리</h2>
        <p className="modal-subtitle">{order.orderNo} · {order.customerName} · {order.fundName}</p>
        <div className="field">
          <label htmlFor="reason">사유 (감사 기록에 남습니다)</label>
          <textarea
            id="reason"
            value={reason}
            onChange={(e) => setReason(e.target.value)}
            autoFocus
            placeholder="재처리 사유를 입력하세요"
          />
        </div>
        <div className="modal-actions">
          <button onClick={onClose} disabled={submitting}>취소</button>
          <button className="primary" onClick={submit} disabled={submitting || !reason.trim()}>
            {submitting ? '처리 중…' : '재처리 확정'}
          </button>
        </div>
      </div>
    </div>
  );
}
