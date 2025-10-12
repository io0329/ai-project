// src/pages/AdminDashboard.jsx

import React from "react";
import AdminSidebar from "../components/AdminSidebar";

const AdminDashboard = () => {
  // 실제 데이터는 API를 통해 받아와야 합니다.
  const dashboardData = {
    totalMembers: 1250,
    totalExercises: 17,
    pendingInquiries: 3,
  };

  const cardStyle = {
    backgroundColor: "white",
    padding: "20px",
    borderRadius: "10px",
    boxShadow: "0 4px 8px rgba(0, 0, 0, 0.1)",
    textAlign: "center",
  };

  return (
    <div style={{ display: "flex" }}>
      <AdminSidebar />
      <div style={{ flex: 1, padding: "40px", backgroundColor: "#e9ecef" }}>
        <h1 style={{ marginBottom: "30px" }}>📊 관리자 대시보드</h1>
        <div
          style={{
            display: "grid",
            gridTemplateColumns: "repeat(3, 1fr)",
            gap: "20px",
          }}
        >
          <div style={cardStyle}>
            <h3>총 회원 수</h3>
            <h2>{dashboardData.totalMembers}</h2>
            <p>PerfectFit에 가입한 전체 회원 수</p>
          </div>
          <div style={cardStyle}>
            <h3>등록된 운동 종류</h3>
            <h2>{dashboardData.totalExercises}</h2>
            [cite_start]<p>현재 제공 중인 전체 운동 종류 수 [cite: 140]</p>
          </div>
          <div style={cardStyle}>
            <h3>미확인 건의사항</h3>
            <h2>{dashboardData.pendingInquiries}</h2>
            <p>확인이 필요한 사용자 건의사항 수</p>
          </div>
        </div>

        <div style={{ marginTop: "40px" }}>
          <h2>최근 활동 로그</h2>
          <ul style={{ listStyle: "none", padding: 0 }}>
            <li style={{ padding: "10px", borderBottom: "1px solid #ddd" }}>
              새로운 회원 '김선호'님이 가입했습니다.
            </li>
            <li style={{ padding: "10px", borderBottom: "1px solid #ddd" }}>
              '스쿼트' 운동의 세부 정보를 수정했습니다.
            </li>
            <li style={{ padding: "10px" }}>
              사용자 '양준석'님의 건의사항에 답변했습니다.
            </li>
          </ul>
        </div>
      </div>
    </div>
  );
};

export default AdminDashboard;
