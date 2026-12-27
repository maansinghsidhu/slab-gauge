# プライバシーポリシー — SlabGauge

**発効日：** 2026年12月27日  
**開発者：** Northfield Software LTD (89 Queens Head Road, Birmingham, UK)  
**連絡先：** maanindersinghsidhu@gmail.com

## 1. ローカルファーストのカード測定
SlabGaugeは、4軸ボーダーセンering計算、角/表面欠陥グレーディング、ROI計算、およびRoomバインダーの保存をすべてデバイス上でローカルに実行します。主要な機能にアカウントやインターネット接続は必要ありません。

## 2. カメラと写真へのアクセス
カメラアクセス（`android.permission.CAMERA`）およびフォトピッカー画像は、4軸レーザーセンeringキャンバス内で選択したカードを表示するためだけに厳密に使用されます。Pro AIパラレル & 角トリアージを明示的に実行しない限り、画像はデバイス内に留まります。

## 3. オプションのGoogleサインイン、クラウド同期 & Gemini AIロジック（Pro）
Googleでサインインし、SlabGauge Proのクラウド同期を使用することを選択した場合、バインダーのエントリはプライベートかつテナント分離されたCloud Firestoreデータベース（`fleet-03-maani` / `slab-gauge`）に保存されます。AIトリアージをトリガーすると、選択されたカードフレームとオプションのメモが、パラレルバリアントと表面/角のリスクを識別する目的でのみFirebase AI Logic（`gemini-2.5-flash`）に送信されます。

## 4. サブスクリプションと請求
アプリ内サブスクリプションおよび買い切りの永久版のロック解除は、Google Play Billingによって安全に処理されます。SlabGaugeが支払いカード番号を収集または保存することは決してありません。

## 5. データの削除
アプリ内でいつでも個別のカードやROIログを削除するか、アカウントおよびクラウドデータの削除リクエストについて maanindersinghsidhu@gmail.com までお問い合わせください。
