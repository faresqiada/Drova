# DROVA

تطبيق توصيل وخدمات رقمية — عميل، كابتن، ومطعم في تطبيق واحد.

## الدعم والتواصل الرسمي

رقم الدعم الرسمي المعتمد من صاحب المشروع:

- **01002429787** (داخل مصر)
- **+201002429787** (دولي)
- واتساب: https://wa.me/201002429787

الرقم ده هو الوحيد المستخدم في التطبيق. مصدره الوحيد في الكود هو
`app/src/main/java/com/example/core/config/DrovaSupportConfig.kt` — أي شاشة تواصل أو دعم
(شاشة «تواصل معنا»، «تواصل مع الإدارة»، وشاشة المطعم) بتقرأ منه، فمفيش رقم مكتوب
في أي مكان تاني. ممنوع نكتب رقم شخصي أو رقم وهمي في أي شاشة دعم.

## البنية

- Kotlin + Jetpack Compose، Material 3، RTL، عربي مصري.
- Firebase: Auth، Firestore، Storage، App Check (مشروع `drova-92fc8`).
- الخرايط: MapLibre Native (`org.maplibre.gl:android-sdk`) مع تايلز OpenFreeMap
  (`https://tiles.openfreemap.org/styles/liberty`) — بدون مفتاح API وبدون فاتورة.
- جيوكودينج: Nominatim (طلب واحد في الثانية كحد أقصى، User-Agent باسم التطبيق).
- المسارات: OpenRouteService — الخطة المجانية (٢٠٠٠ طلب Directions في اليوم).
- مفيش Google Maps ولا مفتاح خرائط في المانيفست.

## البيانات

الشاشات بتقرأ من Firestore في البيلد العادي:

- `restaurants/{ownerUid}` — بيانات المطعم والمنيو (`nameAr`، `deliveryFeeEgp`، `menu[]`).
- `orders/{orderId}` — الطلبات وحالاتها.
- القواعد الأمنية في `firestore.rules` و `storage.rules`.

البيانات التجريبية (`DrovaMockData`) بتظهر في بيلد DEBUG بس، ومش موجودة في أي بيلد عادي.

## البناء

```
./gradlew :app:assembleDebug
```

سكرين شوت الشاشات:

```
./gradlew :app:testDebugUnitTest -Proborazzi.test.record=true
```

الصور بتتكتب في `app/src/test/screenshots/`.

## أدوات

- `tools/roles/assign-roles.mjs` — تعيين أدوار الحسابات (dry-run افتراضيًا، بيرفض
  رقم صاحب المشروع، ومش بيغيّر أي دور غير لما يتشغل بـ`--apply` صريح).
