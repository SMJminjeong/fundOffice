export interface LoginResponse {
  token: string;
  operatorName: string;
  roleCode: string;
}

export interface OrderResponse {
  orderId: number;
  orderNo: string;
  customerName: string;
  fundName: string;
  orderTypeCode: string;
  channelCode: string;
  orderAmount: number | null;
  orderUnits: number | null;
  baseDate: string | null;
  statusCode: string;
  cancelReasonCode: string | null;
  receivedAt: string;
}
