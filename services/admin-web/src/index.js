import React from "react";
import { createRoot } from "react-dom/client";
import App from "./App";
import "./styles/GlobalStyles.css"; // 전역 스타일 파일 임포트

// *******************************************************************
// Tailwind CSS CDN 스크립트 추가:
// 이 스크립트를 통해 브라우저에서 Tailwind 클래스를 해석할 수 있습니다.
const tailwindScript = document.createElement("script");
tailwindScript.src = "https://cdn.tailwindcss.com";
document.head.appendChild(tailwindScript);
// *******************************************************************

const container = document.getElementById("root");
const root = createRoot(container);
root.render(<App />);
