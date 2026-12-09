import { Navigate, Route, Routes } from "react-router-dom";
import { OperatorProviders, useOperatorAuth } from "./providers";
import { OperatorRoutes } from "./routes";

function AppContent() {
  const { token } = useOperatorAuth();

  if (!token) {
    return (
      <main className="mx-auto max-w-lg p-8">
        <h1 className="text-2xl font-bold">DGCM Operations</h1>
        <p className="mt-2 text-slate-600">
          An authenticated operator session is required.
        </p>
        <button
          className="mt-4 rounded bg-slate-900 px-4 py-2 text-white"
          onClick={() => {
            window.location.assign("/login");
          }}
        >
          Go to sign in
        </button>
      </main>
    );
  }

  return (
    <Routes>
      <Route path="/*" element={<OperatorRoutes />} />
      <Route path="*" element={<Navigate to="/" replace />} />
    </Routes>
  );
}

export default function App() {
  return (
    <OperatorProviders>
      <AppContent />
    </OperatorProviders>
  );
}