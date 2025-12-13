import { AlertCircle } from "lucide-react";
import { Button } from "./ui/button";

export function ErrorFallback({
    error,
    resetErrorBoundary,
}: {
    error: Error;
    resetErrorBoundary: () => void;
}) {
    return (
        <div className="min-h-screen flex items-center justify-center bg-gray-50 p-4">
            <div className="max-w-md w-full bg-white p-6 rounded-lg shadow space-y-4 text-center">
                <AlertCircle className="w-10 h-10 mx-auto text-red-500" />
                <h2 className="text-lg font-semibold">Something went wrong</h2>
                <p className="text-sm text-gray-600">{error.message}</p>
                <Button onClick={resetErrorBoundary} className="w-full">
                    Try again
                </Button>
            </div>
        </div>
    );
}