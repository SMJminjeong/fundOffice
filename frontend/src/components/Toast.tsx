interface ToastProps {
  message: string;
  kind?: 'success' | 'error';
}

export function Toast({ message, kind }: ToastProps) {
  return <div className={`toast ${kind ?? ''}`}>{message}</div>;
}
