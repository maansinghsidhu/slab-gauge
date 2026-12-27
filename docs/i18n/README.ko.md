# SlabGauge: 카드 센더링 Lab

**TCG 및 스포츠 카드 수집가를 위한 서브픽셀 4축 카드 센더링 캘리퍼, 결함 평가표, 등급 ROI 계산기 및 제출 바인더 장부.**

## 주요 기능
- **4축 레이저 센더링 캔버스**: 드래그 제스처나 `0.1%` 서브픽셀 D패드, 기울기 보정, 4코너 매크로 줌 돋보기를 사용하여 카드 외곽 테두리와 내부 인쇄 경계를 독립적으로 정렬합니다.
- **결정론적 등급 상한**: 공식 PSA, BGS, CGC, SGC 센더링 허용 오차 및 4코너, 표면, 가장자리 평가 기준에 따라 좌우 및 상하 비율을 매핑합니다.
- **등급 ROI 랩**: 제출 수수료를 지불하기 전에 총 비용 기준, 예상 슬랩 가치, 손익분기 목표 가치, 생카드 대 슬랩 가치 상승폭을 계산합니다.
- **오프라인 바인더 장부 & 홈 위젯**: Room으로 카드를 로컬에 저장하고, 정제된 CSV를 내보내거나 가져오며, 제출 대기열을 위한 Jetpack Glance 위젯을 고정할 수 있습니다.
- **SlabGauge Pro**: Gemini 2.5 Flash 패럴렐/포일 식별 및 코너 백화 마크로 트리아지, PSA/BGS/CGC 제출 전 매니페스트 PDF 내보내기, 다중 기기 Cloud Firestore 바인더 동기화, 적중률 분석 기능을 잠금 해제합니다.

## 개인정보 보호 & 지원
- 개인정보 처리방침: https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#slab-gauge
- 지원: maanindersinghsidhu@gmail.com (Northfield Software LTD, 89 Queens Head Road, Birmingham, UK)
