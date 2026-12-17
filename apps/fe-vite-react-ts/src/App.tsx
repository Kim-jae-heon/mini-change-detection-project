import { CssBaseline, ThemeProvider } from "@mui/material";
import { useState } from "react";
import { BrowserRouter } from "react-router-dom";
import "./App.css";
import { AppRoutes } from "./appmain/app/app.routes";
import { AppEnvProvider } from "./appmain/env/app.env.provider";
import reactLogo from "./assets/react.svg";
import { appTheme } from "./common/env/app.theme";
import viteLogo from "/vite.svg";

export function DefaultHome() {
    const [count, setCount] = useState(0);
    return (
        <>
            <div>
                <a href="https://vite.dev" target="_blank" rel="noopener">
                    <img src={viteLogo} className="logo" alt="Vite logo" />
                </a>
                <a href="https://react.dev" target="_blank" rel="noopener">
                    <img
                        src={reactLogo}
                        className="logo react"
                        alt="React logo"
                    />
                </a>
            </div>
            <h1>Vite + React</h1>
            <div className="card">
                <button onClick={() => setCount((count) => count + 1)}>
                    count is {count}
                </button>
                <p>
                    Edit <code>src/App.tsx</code> and save to test HMR
                </p>
            </div>
            <p className="read-the-docs">
                Click on the Vite and React logos to learn more
            </p>
            <p />
        </>
    );
}

function App() {
    return (
        <ThemeProvider theme={appTheme}>
            <CssBaseline />
            <AppEnvProvider>
                <BrowserRouter
                    basename={import.meta.env.BASE_URL.replace(/\/$/, "")}
                >
                    <AppRoutes />
                </BrowserRouter>
            </AppEnvProvider>
        </ThemeProvider>
    );
}

export default App;
