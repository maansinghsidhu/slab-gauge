# 개인정보 처리방침 — SlabGauge

**시행일:** 2026년 12월 27일  
**개발자:** Northfield Software LTD (89 Queens Head Road, Birmingham, UK)  
**연락처:** maanindersinghsidhu@gmail.com

## 1. 로컬 우선 카드 측정
SlabGauge는 모든 4축 테두리 센더링 계산, 코너/표면 결함 등급, ROI 계산 및 Room 바인더 스토리지를 기기에서 로컬로 수행합니다. 핵심 기능에는 계정이나 인터넷 연결이 필요하지 않습니다.

## 2. 카메라 및 사진 접근
카메라 접근(`android.permission.CAMERA`) 및 사진 선택기 이미지는 4축 레이저 센더링 캔버스 내에서 선택한 카드를 표시하는 용도로만 엄격하게 사용됩니다. Pro AI 패럴렐 및 코너 트리아지를 명시적으로 실행하지 않는 한 이미지는 기기에 유지됩니다.

## 3. 선택적 Google 로그인, 클라우드 동기화 및 Gemini AI 로직 (Pro)
Google로 로그인하고 SlabGauge Pro 클라우드 동기화를 사용하도록 선택한 경우, 바인더 항목은 비공개로 테이넌트가 격리된 Cloud Firestore 데이터베이스(`fleet-03-maani` / `slab-gauge`)에 저장됩니다. AI 트리아지를 실행하면 선택한 카드 프레임과 선택적 메모가 패럴렐 변형 및 표면/코너 위험을 식별할 목적으로만 Firebase AI Logic(`gemini-2.5-flash`)으로 전송됩니다.

## 4. 구독 및 결제
인앱 구독 및 평생 소장판 잠금 해제는 Google Play Billing을 통해 안전하게 처리됩니다. SlabGauge는 결제 카드 번호를 수집하거나 저장하지 않습니다.

## 5. 데이터 삭제
앱 내에서 언제든지 개별 카드나 ROI 로그를 삭제할 수 있으며, 계정 및 클라우드 데이터 삭제 요청은 maanindersinghsidhu@gmail.com으로 문의할 수 있습니다.
