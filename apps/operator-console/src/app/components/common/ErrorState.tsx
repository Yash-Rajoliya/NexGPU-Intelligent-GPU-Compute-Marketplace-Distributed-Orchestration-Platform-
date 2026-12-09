import { Button } from "./Button";

interface ErrorStateProps {
  title?: string;
  message: string;
  onRetry?: () => void;
}

export function ErrorState({
  title = "Something went wrong",
  message,
  onRetry,
}: ErrorStateProps) {
  return (
    <section
      role="alert"
      className="rounded-xl border border-red-200 bg-red-50 p-5"
    >
      <h2 className="font-semibold text-red-900">{title}</h2>
      <p className="mt-2 break-words text-sm text-red-800">{message}</p>
      {onRetry && (
        <Button
          variant="secondary"
          className="mt-4 border-red-300 text-red-800"
          onClick={onRetry}
        >
          Try again
        </Button>
      )}
    </section>
  );
}