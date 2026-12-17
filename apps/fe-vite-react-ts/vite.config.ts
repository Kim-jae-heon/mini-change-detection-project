import react from "@vitejs/plugin-react";
import { defineConfig } from "vite";

// https://vite.dev/config/
// eslint-disable-next-line @typescript-eslint/no-explicit-any
const basePath: string = (globalThis as any).process?.env?.VITE_BASE_PATH ?? "/";

export default defineConfig({
    base: basePath,
    plugins: [react()],
    server: {
        host: "0.0.0.0",
        port: 8180,
        // https: true,
        // https: {
        //     key: fs.readFileSync('path/to/key.pem'),
        //     cert: fs.readFileSync('path/to/cert.pem'),
        // },
    },
});
