import React from "react";
import { createRoot } from "react-dom/client";
import App from "./studio/App";
import "./generated/theme.css";

const root = document.getElementById("root");

if (!root) {
  throw new Error("Missing workbench root element");
}

createRoot(root).render(
  <React.StrictMode>
    <App />
  </React.StrictMode>,
);
