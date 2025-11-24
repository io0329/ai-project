import os
import json
import glob
import numpy as np
import matplotlib.pyplot as plt
from matplotlib import cm

# --- 설정: 결과 파일 경로 ---
RESULTS_DIR = r"D:\GC\ato\ai-proejct\ai\models\results"

# --- 설정: 한글 폰트 ---
try:
    plt.rc('font', family='Malgun Gothic')
    plt.rc('axes', unicode_minus=False)
except:
    pass


def load_all_metrics(result_folder):
    """폴더 내 JSON에서 3가지 지표를 모두 추출합니다."""
    json_files = glob.glob(os.path.join(result_folder, "*_result.json"))

    if not json_files:
        print("❌ 파일이 없습니다.")
        return {}

    data_map = {}

    for filepath in json_files:
        try:
            with open(filepath, 'r', encoding='utf-8') as f:
                res = json.load(f)

            name = res.get('exercise_name')
            if not name:
                name = os.path.basename(filepath).split('_')[0]

            metrics = res.get('metrics', {})

            current_f1 = metrics.get('f1_score', 0)

            if name not in data_map or current_f1 > data_map[name]['f1']:
                data_map[name] = {
                    'Precision': metrics.get('precision', 0),
                    'Recall': metrics.get('recall', 0),
                    'F1-Score': metrics.get('f1_score', 0),
                    'f1': current_f1
                }
        except:
            continue
    return data_map


def draw_bar_chart(data_map, metric_name, color_map, save_name):
    """특정 지표 하나만 골라서 막대 차트를 그립니다."""
    if not data_map:
        return

    # 데이터 준비
    labels = list(data_map.keys())
    values = [d[metric_name] for d in data_map.values()]

    # (선택) 값 기준 정렬 (높은 순서대로)
    # sorted_indices = np.argsort(values)[::-1]
    # labels = [labels[i] for i in sorted_indices]
    # values = [values[i] for i in sorted_indices]

    # 그래프 생성
    fig, ax = plt.subplots(figsize=(14, 7))  # 가로로 긴 형태

    # --- 막대 그리기 ---
    x_pos = np.arange(len(labels))

    # 색상 그라데이션 (값이 높을수록 진하게)
    norm = plt.Normalize(0.6, 1.0)
    colors = color_map(norm(values))

    bars = ax.bar(x_pos, values, color=colors, alpha=0.9, edgecolor='grey', width=0.6)

    # --- 기준선 (Target 80%) ---
    ax.axhline(y=0.8, color='red', linestyle='--', linewidth=2, label='Target (80%)', zorder=5)

    # --- 꾸미기 ---
    ax.set_xticks(x_pos)
    ax.set_xticklabels(labels, rotation=45, ha='right', fontsize=11, fontweight='bold')

    ax.set_ylim(0, 1.1)
    ax.set_yticks([0.0, 0.2, 0.4, 0.6, 0.8, 1.0])
    ax.set_yticklabels(['0%', '20%', '40%', '60%', '80%', '100%'], fontsize=10)

    # 80% 라벨 강조
    ax.text(-0.8, 0.8, 'Target 80%', color='red', va='center', fontweight='bold')

    ax.grid(axis='y', linestyle='--', alpha=0.5)

    # 테두리 정리
    ax.spines['top'].set_visible(False)
    ax.spines['right'].set_visible(False)

    # --- 값 표시 (막대 위) ---
    for bar, value in zip(bars, values):
        height = bar.get_height()

        # 글자 위치 및 색상
        text_color = 'black'
        font_weight = 'normal'

        # 80% 넘으면 굵게 표시
        if value >= 0.8:
            font_weight = 'bold'

        ax.text(
            bar.get_x() + bar.get_width() / 2.0,
            height + 0.01,
            f"{value:.1%}",
            ha='center', va='bottom',
            fontsize=10, fontweight=font_weight, color=text_color
        )

    # 타이틀
    plt.title(f"PERFECT FIT AI 성능 분석 - {metric_name}", size=18, fontweight='bold', pad=20)

    # 저장
    plt.tight_layout()
    plt.savefig(save_name, dpi=300)
    print(f"✅ 저장 완료: {save_name}")
    plt.close()


if __name__ == "__main__":
    print("데이터 분석 중...")
    data = load_all_metrics(RESULTS_DIR)

    if data:
        # 1. Precision (파란색 계열)
        draw_bar_chart(data, 'Precision', cm.Blues, "precision_bar.png")

        # 2. Recall (초록색 계열)
        draw_bar_chart(data, 'Recall', cm.Greens, "recall_bar.png")

        # 3. F1-Score (주황/붉은색 계열)
        draw_bar_chart(data, 'F1-Score', cm.Oranges, "f1_bar.png")

        print("\n🎉 모든 막대 차트 생성 완료!")
    else:
        print("데이터가 없습니다.")