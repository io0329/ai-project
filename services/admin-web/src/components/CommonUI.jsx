import React from "react";
import { XIcon, UserIcon, MailIcon, CalendarIcon } from "./IconLibrary.jsx";

/**
 * 범용 모달 레이아웃 컴포넌트
 */
export const ModalLayout = ({ children, onClose, title }) => (
  <div className="fixed inset-0 z-50 overflow-y-auto bg-black bg-opacity-50 flex justify-center items-start pt-10 sm:items-center sm:pt-0">
    <div
      className="bg-white rounded-xl shadow-2xl m-4 max-w-4xl w-full transform transition-all duration-300 ease-out"
      role="dialog"
      aria-modal="true"
      aria-labelledby="modal-title"
      onClick={(e) => e.stopPropagation()}
    >
      <div className="p-6 sm:p-8">
        <div className="flex justify-between items-center pb-4 border-b">
          <h2
            id="modal-title"
            className="text-xl font-extrabold text-indigo-700"
          >
            {title}
          </h2>
          <button
            onClick={onClose}
            className="text-gray-400 hover:text-gray-600 transition p-1 rounded-full hover:bg-gray-100"
          >
            <XIcon className="w-6 h-6" />
          </button>
        </div>
        <div className="mt-6">{children}</div>
      </div>
    </div>
  </div>
);

/**
 * 상세 정보 항목 컴포넌트 (수정 가능/불가능 필드)
 */
export const DetailItem = ({
  icon: Icon,
  label,
  value,
  name,
  isEditing,
  onChange,
  type = "text",
  readOnly = false,
  isSelect = false,
  options = [],
}) => (
  <div className="flex items-center space-x-4 p-2 bg-gray-50 rounded-lg">
    <Icon className="w-5 h-5 text-indigo-500 flex-shrink-0" />
    <span className="text-xs font-medium text-gray-500 w-24">{label}</span>
    {isEditing && !readOnly ? (
      isSelect ? (
        <select
          name={name}
          value={value}
          onChange={onChange}
          className="w-full border border-gray-300 rounded-lg p-1.5 text-sm focus:ring-indigo-500 focus:border-indigo-500 bg-white"
        >
          {options.map((opt) => (
            <option key={opt} value={opt}>
              {opt}
            </option>
          ))}
        </select>
      ) : (
        <input
          type={type}
          name={name}
          value={
            type === "number" && !isNaN(value) ? Number(value) : value || ""
          }
          onChange={(e) => {
            const val =
              type === "number" ? Number(e.target.value) : e.target.value;
            onChange({ target: { name: e.target.name, value: val } });
          }}
          className="w-full pl-10 pr-4 py-3 border border-gray-300 rounded-lg focus:ring-indigo-500 focus:border-indigo-500 text-base transition"
        />
      )
    ) : (
      <span className="font-semibold text-gray-800 flex-1 truncate">
        {value || "정보 없음"}
      </span>
    )}
  </div>
);

/**
 * 문의사항 모달 내에서 사용하는 정보 필 (Info Pill) 컴포넌트
 */
export const InfoPill = ({ icon: Icon, label, value }) => (
  <div className="flex items-center mr-6">
    <Icon className="w-3 h-3 mr-1 text-gray-400" />
    <span className="font-medium mr-1">{label}:</span>
    <span className="font-semibold text-gray-800">{value}</span>
  </div>
);
