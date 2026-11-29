# YAWMI — Metallic Gold Design
## التقرير الموحّد النهائي للتدقيق الشامل وتقييم الاستقرار (Consolidated Project Audit & Stability Assessment)

**تاريخ التدقيق:** 2026-11-29 (`01:54 UTC` / 2026-11-28 `17:54 -08:00`)  
**نطاق المهمة:** تدقيق هندسي وبصري وتوثيقي شامل للنسخة الحالية على القرص فقط (Read-Only Audit) — **لم يتم تعديل أو إنشاء أو حذف أو إعادة تسمية أي ملف برمجي أو اختباري أو إعدادي** باستثناء إنشاء ملف التقرير هذا فقط.  
**المرجع الحالي في بيئة العمل:** النسخة المتزامنة من `https://github.com/mahmoudmamlouki18-rgb/YAWMI-1.git` (`60768c1` على القرص بتاريخ `2026-11-29T01:15–01:16Z`) وما تلاها من تشغيل جزئي للاختبارات وتجميع حزمة `app-debug.apk`.

---

## 1. الملخص التنفيذي (Executive Summary)

| المعيار | الحالة | الخلاصة الهندسية |
|---|---|---|
| **اكتمال التصميم على شاشة اليوم والهيكل** | **مكتمل على الشاشة الرئيسية (`TodayScreen` + `YawmiShell`) / جزئي على بقية الشاشات** | بطاقة الإنجاز اليومي (`DailyProgressCard`)، بطاقات الإحصائيات الأربع (`MetricChipCard`)، بطاقتا الأولويات والجدول القادم (`YawmiMetallicSectionCard`)، زر `YawmiMetallicFab`، وشريط التنقل السفلي (`YawmiMetallicBottomBar`) في الوضعين الداكن والفاتح و`RTL`/`LTR` منفذة بتفاصيل معدنية عالية الدقة. في المقابل، بقية الشاشات (`TasksScreen`، `CalendarScreen`، `TaskDetailScreen`، `HabitsGoalsScreen`، `StatsSettingsScreen`) ما زالت تعتمد على أسطح Material 3 التقليدية دون ربط مكونات `YawmiMetallicButton` / `YawmiMetallicOutlinedButton` / `YawmiMetallicFilterChip` المشتركة (التي يبلغ استخدامها الإنتاجي الفعلي **0**). |
| **الحالة البنائية (`assembleDebug`)** | **ناجح ومحدّث (`PASS`)** | حزمة `app/build/outputs/apk/debug/app-debug.apk` (`20,855,827` بايت، مجمّعة في `2026-11-29T01:27:22.620Z`) **أحدث من جميع ملفات المصدر** (`2026-11-29T01:16:25Z`). |
| **حالة الاختبارات الحالية على القرص** | **تحذير (`WARNING` — تغطية حالية جزئية)** | ملفات XML الحالية في `app/build/test-results/testDebugUnitTest/` تغطي **11 حزمة فقط (`63 / 63 PASSED`، `0 FAILED`، `0 SKIPPED`)** بتاريخ `2026-11-29T01:22–01:25Z`. **لا توجد ملفات XML حالية على القرص لـ 21 حزمة أخرى** (بما فيها الحزم المعدنية المباشرة `MetallicGoldThemeContrastTest` و`Unit2C1ADailyProgressCardTest` و`YawmiMetallic*` و`Unit3B4TodayLifecycleAndTimeTest` و`Unit4A2DTimePickerAndEditorTest`) بعد آخر تحديثات `TodayScreen.kt` و`YawmiMetallicFab.kt` و`YawmiShell.kt`. |
| **التباين وإتاحة الوصول (`WCAG 2.1`)** | **تحذير (`WARNING`)** | تتفاوت نسب التباين حسب المناطق اللونية: في `DailyProgressCard` التدرج الذهبي موحّد في الداكن والفاتح دون `legibilityScrimBrush`؛ البدايات والنهايات الداكنة للتدرج (`#7B5412`، `#8F6216`، `#9E6F1A`) تعطي تبايناً `2.80:1`–`4.26:1` مع `GOLD_INK` و`2.42:1`–`3.68:1` مع `#2A1E08`، بينما تحقق المنطقة الوسطى `6.22:1`–`14.61:1`. في الوضع الفاتح لـ `MetricChipCard`، يسجل `LightOverdue` (`#C44B37`) نسبة `3.83:1`–`4.49:1` و`LightSuccess` (`#2E7D52`) نسبة `4.05:1`–`4.75:1` (مقبولة للنص الكبير `18.sp Bold`، وأقل من `4.5:1` لأيقونة الشارة الصغيرة). |
| **الاستقرار والأداء والمعمارية** | **سليم وظيفياً (`PASS` مع ملاحظة ازدواجية التصميم)** | لا توجد أي تغييرات على Room Schema v1 (`1.json`) أو `TodayViewModel` أو قواعد الأعمال أو النوايا/الإشعارات. لا توجد أي حلقات animation مستمرة (`0` استخدامات لـ `infiniteRepeatable` / `rememberInfiniteTransition` / `animate*AsState`). توجد ازدواجية برمجية في تعريفات الذهب عيار 24 و`draw*PinpointGlint` عبر 3 ملفات بدلاً من مركزيتها في `MetallicGold.kt`. |

---

## 2. الحالة الحالية للمشروع (Current Project State)

### أ. حالة مستودع Git والعمليات الجارية
- **حالة Git:** لا يوجد مجلد `.git` داخل بيئة العمل (`NO_GIT`)؛ المشروع يمثل نسخة مصدّرة/متزامنة تحتوي على جميع الملفات حتى الالتزام المرجعي `60768c1` مع تقارير المراحل السابقة في الجذر (`22` ملف توثيق/تقرير سابق في الجذر).
- **العمليات الجارية (`ps` / `manage_task`):**
  - لا توجد أي مهام بناء أو اختبار نشطة، ولا توجد عمليات `Gradle Test Executor` أو `adb` أو محاكيات نشطة.
  - توجد عملية `GradleDaemon 9.3.1` خاملة واحدة فقط (`PID 1715`).

### ب. البنية الفعلية للمشروع
- **حزم الإنتاج (`app/src/main/java/com/example/`):**
  - **الهوية والتشغيل:** `YawmiApplication.kt`، `MainActivity.kt`
  - **التنقل:** `presentation/navigation/YawmiRoutes.kt`، `presentation/navigation/YawmiShell.kt`
  - **نظام التصميم والسمات:** `ui/theme/` (`Color.kt`، `MetallicGold.kt`، `Theme.kt`، `Type.kt`، `Shapes.kt`)
  - **المكونات المعدنية المشتركة:** `ui/components/` (`YawmiMetallicModifiers.kt`، `YawmiMetallicCard.kt`، `YawmiMetallicChip.kt`، `YawmiMetallicButton.kt`، `YawmiMetallicProgress.kt`، `YawmiMetallicFab.kt`)
  - **شاشة اليوم (`Today`):** `feature/dashboard/TodayScreen.kt` (`2,261` سطراً)، `feature/dashboard/TodayViewModel.kt`
  - **الشاشات والمكونات الأخرى:** `feature/tasks/` (`TasksScreen.kt`، `TasksViewModel.kt`، `detail/TaskDetailScreen.kt`، `components/CategoryManagerSheet.kt`، `components/TaskEditorSheet.kt`، إلخ)، `feature/calendar/CalendarScreen.kt`، `feature/habits/HabitsGoalsScreen.kt`، `feature/settings/StatsSettingsScreen.kt`، `feature/common/FoundationDestinationPlaceholder.kt`
  - **النواة والبيانات والتذكيرات:** `core/database/` (`YawmiDatabase.kt` وSchema `1.json`)، `data/local/`، `domain/`، `reminder/`
- **الخطوط والموارد والصور المرفقة:**
  - الخطوط المحلية (`app/src/main/res/font/`): `ibm_plex_sans_arabic.ttf` (`SHA-256: f8c691...`) و`jetbrains_mono.ttf` (`SHA-256: a187c7...`).
  - الأيقونات والرسوم (`app/src/main/res/drawable/`): `ic_launcher_background.xml`، `ic_launcher_foreground.xml`، `ic_yawmi_notification.xml`، `yawmi_official_icon_foreground.png`.
  - ملفات `public/assets/aistudio/` (`5` ملفات PNG مرجعية/ساكنة مضمنة مسبقاً: `file_00000000...png`, `Paste_November_25...`, `Picsart_26-11-26...png`, `screenshot_1_40202507.png`, `screenshot_1_e07408f9.png`) — لا يُشار إليها من كود Kotlin.
- **مجموعة الاختبارات على القرص:**
  - `33` ملف اختبار وحدة/Robolectric في `app/src/test/java/com/example/`.
  - `1` ملف اختبار مُجهّز (`ExampleInstrumentedTest.kt`) في `app/src/androidTest/java/com/example/`.

---

## 3. جرد تصميم Real Metallic Gold الفعلي (Metallic Gold Design Inventory)

### A. بطاقة الإنجاز اليومي (`DailyProgressCard` — `TodayScreen.kt:388–1150`)
- **الحاوية والطبقات:** مبنية عبر تغليف `YawmiMetallicCard(style = YawmiMetallicCardStyle.GOLD_ACCENTED, shape = RoundedCornerShape(18.dp))` وبداخلها `Box` مقصوص بـ `clip(cardShape)` و`drawWithCache`. *(ملاحظة معمارية: `foilBaseBrush` المرسومة أولاً تغطي خلفية `YawmiMetallicCard` بالكامل وتجعل خلفية الكارت الأم زائدة بصرياً).*
- **اللوح المعدني عيار 24 قيراطاً (`foilBaseBrush`):** تدرج قطري من **6 نقاط معتمة بالكامل (`alpha = 1.0f`)**، موحّد في الوضعين الداكن والفاتح:
  - `#7B5412` (`0.00f`) → `#9E6F1A` (`0.15f`) → `#C9982C` (`0.34f`) → `#F0C64C` (`0.56f`) → `#F7E292` (`0.76f`) → `#8F6216` (`1.00f`).
  - ينعكس اتجاه التدرج بين `LTR` و`RTL` عبر `ringSideEndX` (`width` / `0`) و`textSideStartX` (`0` / `width`).
- **الانعكاسات والطبقات المضافة (داخل `clipPath`):**
  1. `medallionSweepGlow`: تدرج شعاعي عند موضع الميدالية (`#FFF4C8` / `#F0C64C` / `#C9982C` إلى `Transparent`).
  2. `topRibbonPath` + `foldShadowPath` + `foldCrestPath` + `foldCrestLinePath`: انحناءات `cubicTo` علوية وسفلية مرسومة بفرش مائلة مع خط قمة مضيء.
  3. 3 خطوط انعكاس قطرية (`streakBrush1`, `streakBrush2`, `streakBrush3`) مع خط ظل برونزي دقيق أسفل الخط الأول.
- **الحواف المشطوفة ونقاط اللمعان:**
  - `outerDropLipBrush` (`2.4.dp`، `#9E6F1A` → `#63410B`)، و`primaryRimBrush` (`1.5.dp`، 5 نقاط ذهبية من `#FFF4C2` إلى `#F7E292`)، وحافتين داخليتين (`0.8.dp`) في `innerBevelPath`.
  - **3 نقاط بريق مركّزة (`drawPinpointGlint`)**: زاوية عليا رئيسية (`radius = 14.dp`, `crossArm = 5.dp`)، زاوية سفلية (`10.dp`, `3.5.dp`)، وبريق علوي ثانوي (`10.dp`, بدون أشعة صليبية).
- **الميدالية وحلقة التقدم (`74.dp` داخل حاوية `padding(5.dp)`):**
  - بئر القرص: `Color(0xFF0C0C0C)` في الداكن و`DarkPrimaryContainer (#2C2412)` في الفاتح مع `discWellBrush` + `contactShadowBrush` + `innerBevelBrush` + `bezelRimBrush` (`sweepGradient` من 8 نقاط) + بريق قمة.
  - الدلالات: تُمرّر عبر `YawmiMetallicProgressRing(..., showPercentage = false, trackColor = ringTrackColor, content = {})`، بينما يُرسم فوقه القوس الأسطواني متعدد الطبقات (`outerChamferBrush` + `cylindricalSweepGoldBrush` 10 نقاط + `specularRidgeBrush` + `innerShadow` + بريق القمة عند `sanitizedRatio >= 0.88f`).
  - النسبة: `Text("$percentInt%")` بخط `JetBrainsMonoFontFamily`، وزن `Bold`، حجم `15.sp`، لون `GOLD_CHAMPAGNE` (`#F7E7A1`) ووسم `today_progress_percent`.
- **ألوان النصوص وفحص القراءة:**
  - العنوان (`progressTitle`): `GOLD_INK` (`#111111`)، `titleLarge` Bold.
  - الملخص (`today_progress_summary`): `Color(0xFF2A1E08)`، `bodyMedium`.
  - **غياب طبقة التباين (`legibilityScrimBrush`):** أُزيل جيب التباين الذي كان موجوداً في تقرير Stage 2C.1A؛ يعتمد الوضوح هنا على سطوع منتصف التدرج، بينما النهاية الداكنة عند `1.00f` (`#8F6216`) وبداية التدرج (`#7B5412`) تسجلان تبايناً دون `4.5:1` (التفاصيل الرقمية في القسم 6).

---

### B. بطاقات الإحصائيات الأربع (`MetricChipCard` — `TodayScreen.kt:252–294, 1153–1380`)
- **البنية:** 4 بطاقات متساوية العرض (`Modifier.weight(1f)`) داخل `Row(spacedBy(10.dp))` مع `Surface(shape = RoundedCornerShape(14.dp), color = Color.Transparent, shadowElevation = 3.dp Dark / 2.dp Light)` و`Box` بـ `drawWithCache` (تراجعت عن استدعاء `opaqueMetallicCardSurface` المذكور في تقرير Stage 2C.1B لصالح رسم مباشر).
- **الأسطح المعتمة (`alpha = 1.0f`):**
  - **الداكن:** أوبسيديان دافئ `#1F190F` → `#15120B` → `#0E0C08` → `#19140C`.
  - **الفاتح:** عاج دافئ `#FCF8EE` → `#F6EFE0` → `#EEE6D4` → `#F8F3E7`.
- **اللمعان والحواف:** `cornerGlowBrush` (`GOLD_BRIGHT` `0.12f` داكن / `0.15f` فاتح)، خط قطري `streakBrush` (`0.9.dp`)، حافة داخلية `innerHighlightBrush` (`0.7.dp`)، إطاران خارجيان (`outerChamferBrush` `1.7.dp` + `primaryRimBrush` `1.25.dp`/`1.15.dp`)، ونقطة بريق ركنية واحدة (`8.5.dp`, `crossArm = 2.8.dp`).
- **الأيقونات والشارات والأرقام:**
  - شارة دائرية `26.dp` بخلفية شبه شفافة (`accentColor.copy(alpha = 0.14f/0.12f)`) وحد `0.75.dp` (`0.36f/0.28f`) وأيقونة `15.dp`.
  - القيمة بخط `JetBrainsMonoFontFamily` `18.sp Bold` بالألوان الدلالية (`onSurface` للإجمالي، `semantic.success` للمكتملة، `primary` للمتبقية، `semantic.overdue` للمتأخرة)، والتسمية `labelSmall` بلون `onSurfaceVariant` (مع `maxLines = 1, Ellipsis`).

---

### C. بطاقتا الأقسام (`ImportantPrioritiesSectionCard` و`UpcomingScheduleSectionCard` — `TodayScreen.kt:1382–1957`)
- **المكوّن المشترك الموضعي:** `YawmiMetallicSectionCard(tier: YawmiSectionMetallicTier)` بدرجتين:
  - **`PRIORITY` (`ImportantPrioritiesSectionCard`):** ارتفاع ظل `5.dp` داكن / `3.dp` فاتح؛ خلفية معتمة (`#231B0F`→`#18130B`→`#110D08`→`#1C160B` داكن | `#FCF7EB`→`#F5ECD7`→`#EDE2C7`→`#F7F0DF` فاتح)؛ موج سفلي `wavePath` مع خط `curveStrokePath` (`1.1.dp`)؛ إطاران خارجيان (`2.2.dp` + `1.45.dp`/`1.35.dp`)؛ و**نقطتا بريق** (`12.dp` و`9.dp`).
  - **`SCHEDULE` (`UpcomingScheduleSectionCard`):** ارتفاع ظل `3.dp` داكن / `2.dp` فاتح؛ خلفية معتمة أهدأ (`#1A150E`→`#13100B`→`#0D0B08`→`#15120C` داكن | `#FCF9F2`→`#F6F1E5`→`#EEE8D9`→`#F8F4EA` فاتح)؛ حواف أخف (`1.65.dp` + `1.15.dp`/`1.05.dp`)؛ و**نقطة بريق واحدة مخففة** (`10.dp`).
- **العناوين والفواصل والحالات الفارغة:**
  - `SectionCardHeader`: أيقونة `Flag` (`GOLD_BRIGHT`/`primary`) أو `EventAvailable` (`GOLD_BASE`/`primary`) + عنوان `titleMedium Bold` بلون `onSurface` + زر `TextButton` («عرض الكل» مع `KeyboardArrowRight` المعكوس تلقائياً بـ `AutoMirrored` و`minimumInteractiveComponentSize()`).
  - الفواصل بين المهام: `GOLD_BASE.copy(alpha = 0.22f)` للأولويات و`0.16f` للجدول في الداكن، و`semantic.borderSubtle` في الفاتح.
  - الحالة الفارغة (`SectionEmptyState`): هالة شعاعية + 3 نقاط بريق دائرية ثابتة (بدون أي أنيميشن)، مع شارة الساعة المصغرة على `CalendarMonth` في الجدول القادم.

---

### D. الزر العائم (`YawmiMetallicFab` — `YawmiMetallicFab.kt:50–379` و`TodayScreen.kt:320–351`)
- **الشكل والمقاس:** داخل `TodayScreen.kt`، حجمه `58.dp` بشكل `CircleShape` (`minimumInteractiveComponentSize()` مضمنة داخل `YawmiMetallicFab` التي تفرض `defaultMinSize(56.dp)` أيضاً) محاط بغلاف `Box` يرسم هالة خلفية شعاعية ثابتة (`GOLD_BRIGHT 0.28f` داكن / `GOLD_BASE 0.22f` فاتح).
- **خامة 24k والتفاعل:**
  - الحالة العادية: تدرج معتم 6 نقاط (`#8B5F14` → `GOLD_DEEP` → `#C9982C` → `#F0C64C` → `#F7E292` → `#9E6F1A`) + `sweepGlowBrush` + `topRibbonPath` + `foldCrestPath` + خطين قطريين + حافتين (`2.2.dp` و`1.4.dp`) + بريقان (`10.dp` و`7.5.dp`) + ارتفاع `6.dp`.
  - حالة الضغط (`isPressed`): تعتيم التدرج (`#7B5412` → `#9E6F1A` → `GOLD_DEEP` → `#C9982C` → `#EBC14A` → `#7B5412`) وتقليص اللمعان (`glowFactor = 0.55f`) وخفض الارتفاع إلى `2.dp` مع Material `ripple(color = iconTint)`.
  - حالة التعطيل (`!enabled`): `surfaceContainerHigh` + إطار `outlineVariant` (`1.dp`) + ارتفاع `0.dp`.
  - لون الأيقونة: `palette.inkOnFoil` (`GOLD_INK #111111`) في الحالة المفعّلة، و`onSurfaceVariant` عند التعطيل.

---

### E. شريط التنقل السفلي والقضيب الجانبي (`YawmiMetallicBottomBar` و`NavigationRail` — `YawmiShell.kt:122–748`)
- **التكيّف مع العرض (`BoxWithConstraints`):**
  - **`maxWidth < 600.dp` (الهواتف):** يظهر `YawmiMetallicBottomBar` (مخفي في `TaskDetailRoute`):
    - حاوية `RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp)` بخلفية متدرجة (`#17130C` → `#0E0C08` داكن | `White` → `#F6F1E5` فاتح) وإطار علوي `topRimBrush` (`1.25.dp`) مع مراعاة `WindowInsets.navigationBars`.
    - التبويب النشط/المضغوط (`isGoldActive = selected || isPressed`): بلاطة `RoundedCornerShape(14.dp)` بارتفاع أدنى `56.dp` مرسومة بـ 6 نقاط 24k ذهبية مطابقة تقريباً للـ FAB مع `sweepGlowBrush` و`topRibbonPath` و`foldCrestPath` و`streakBrush` وحواف مشطوفة وبريقين (`drawNavPinpointGlint`) وأيقونة مملوءة + نص عريض بلون `GOLD_INK #111111`.
    - التبويب غير النشط: أيقونة ونص `#F3EFE6` و`#DAD4C7` في الداكن، و`onSurfaceVariant` في الفاتح، تفصل بينها فواصل `1.dp × 30.dp` (`#2D271A` داكن / `semantic.borderSubtle` فاتح) تُخفى تلقائياً بجوار أي تبويب نشط/مضغوط.
  - **`maxWidth >= 600.dp` (الأجهزة اللوحية/الشاشات العريضة):** يستبدله بـ `NavigationRail` (`Color(0xFF13100A)` داكن / `surface` فاتح، مؤشر `GOLD_BASE`، أيقونة محددة `GOLD_INK`، نص محدد `GOLD_CHAMPAGNE` داكن / `primary` فاتح).

---

### F. السمة الداكنة والفاتحة والخطوط (`Color.kt`, `MetallicGold.kt`, `Theme.kt`, `Type.kt`, `Shapes.kt`)
- **التكامل في `Theme.kt`:** يوفر `YawmiTheme` كلاً من `MaterialTheme` (`YawmiDarkColorScheme` و`YawmiLightColorScheme`) و`LocalYawmiSemanticColors` و`LocalYawmiMetallicPalette` (ملاحظة: `dynamicColor` معطل فعلياً، وتظل قيمتا `DarkTheme`/`LightTheme` من الهوية الذهبية هي الفعالة).
- **ملاحظة التباين في `Container` vs الشاشة:** `DarkBackground` في `Color.kt` هو `#111111`، بينما `TodayScreen.kt:203` و`YawmiShell.kt:214` يفرضان `Color(0xFF0D0B08)` للأوبسيديان الأعمق في الوضع الداكن عبر `if (palette.isDark)` دون إضافته كتوكن رسمي في `Color.kt`.
- **الخطوط والأشكال:** خط الواجهة العربية/اللاتينية `IbmPlexSansArabicFontFamily` وخط الأرقام `JetBrainsMonoFontFamily` محددان في `Type.kt` وموجودان محلياً في `res/font/`.

---

## 4. القائمة الكاملة للملفات المعدّلة والمضافة والمحمية (Complete Modified Files List)

> **تنبيه منهجي:** نظراً لعدم وجود مجلد `.git` في بيئة العمل، يستند العمود `Change Type` إلى المقارنة الموثقة عبر تقارير المراحل (`Stage 2A`، `Stage 2B`، `Stage 2C.1A`، `Stage 2C.1B`) مقابل النسخة النهائية الموجودة على القرص بعد المزامنة الأخيرة.

| مسار الملف (`File Path`) | نوع التغيير (`Change Type`) | الغرض (`Purpose`) | بصمة SHA-256 الحالية | الحالة (`Status`) |
|---|---|---|---|---|
| `app/src/main/java/com/example/ui/theme/Color.kt` | `Modified` (Stage 2A) | إضافة توكنات Real Metallic Gold وضبط لوحات Dark/Light مع حفظ التوافق العكسي | `b33a4bd651e1ef884e04e99c9e522f697bae8960841d8b1610f3fbedf99b5636` | متطابق مع Stage 2A/2B/2C1B |
| `app/src/main/java/com/example/ui/theme/MetallicGold.kt` | `Added` (Stage 2A) | `YawmiMetallicPalette` و`LocalYawmiMetallicPalette` وفرش التدرج الاتجاهية LTR/RTL | `ae667c1e1f4840718dd8f450ee9c28455ba684778c1042261ce90b1192087982` | متطابق مع Stage 2A/2B/2C1B |
| `app/src/main/java/com/example/ui/theme/Theme.kt` | `Modified` (Stage 2A) | ربط `YawmiDark/LightColorScheme` و`LocalYawmiMetallicPalette` داخل `YawmiTheme` | `efc11ffc93f724b55f51252b0cd7df1547ed98b796be4d57f4c953b627b20221` | متطابق مع Stage 2A/2B/2C1B |
| `app/src/main/java/com/example/ui/components/YawmiMetallicModifiers.kt` | `Added` (Stage 2B.1) | معدّلات الإطار والخلفية وحسابات التباين WCAG (`accessibleInkOn`) | `7aab97a931e673dea49e7abc84d612f044eef074c62fbfc2e3ff77b5cb17d763` | متطابق مع Stage 2B/2C1B (مستخدم جزيئاً فقط) |
| `app/src/main/java/com/example/ui/components/YawmiMetallicButton.kt` | `Added` (Stage 2B.2) | مكونات `YawmiMetallicButton` و`YawmiMetallicOutlinedButton` | `a5b4f7e7fa094ea3c44715613bbf318614f664ef2ed3d0e5274e994c231d35eb` | **غير مستخدم في أي شاشة إنتاج** |
| `app/src/main/java/com/example/ui/components/YawmiMetallicCard.kt` | `Added` (Stage 2B.3) | مكون `YawmiMetallicCard` بمستويات `SUBTLE` و`ELEVATED_SHEEN` و`GOLD_ACCENTED` | `60d39104f017842b1fd00b5366c5e20bd6eccf328f71ff9b0bf362ab50a9dd9a` | يُستخدم في `DailyProgressCard` فقط (يُغطى بطبقة معتمة) |
| `app/src/main/java/com/example/ui/components/YawmiMetallicChip.kt` | `Added` (Stage 2B.3) | مكون `YawmiMetallicFilterChip` المعدني | `381ba0e2956faa4c946f3f26aa5a5c0f6e9667dc52640460b17bd6d1d40ed909` | **غير مستخدم في أي شاشة إنتاج** |
| `app/src/main/java/com/example/ui/components/YawmiMetallicProgress.kt` | `Added` (Stage 2B.4) | حلقة التقدم الدائرية `YawmiMetallicProgressRing` ودلالات إمكانية الوصول | `f61c459db707a2a20ae440adc565a53860ad11183932c0ccd827356be8b21985` | مستخدم لطبقة الدلالات في `DailyProgressCard` |
| `app/src/main/java/com/example/ui/components/YawmiMetallicFab.kt` | `Added` (2B.2) + `Modified` (Post-2C1B) | ترقية FAB إلى طبقة 24k معتمة مع لمعان وحواف مشطوفة وبريقين وحالة ضغط | `47d0118ed6263cc9a51d684b2a4c3a64bcd849572ac1854be7e704782d02f346` | **محدّث بعد Stage 2B/2C1B — بلا XML اختبار حالي له** |
| `app/src/main/java/com/example/feature/tasks/components/CategoryManagerSheet.kt` | `Modified` (Stage 2B.1) | استخدام `accessibleInkOn(swatchColor)` لضمان تباين أيقونة الاختيار | `c5b648eb5fd0e426b987030148ab221de4499bb04215f469269860d5cc3af4a8` | متطابق مع Stage 2B/2C1A |
| `app/src/main/java/com/example/feature/dashboard/TodayScreen.kt` | `Modified` (2C1A/2C1B/Post-2C1B) | التصميم المعدني الكامل لبطاقة الإنجاز، الإحصائيات، الأولويات، الجدول القادم، وهالة FAB | `b2b8332053b82c82340052f4c2f5c7e431742f0e9c4bfe5afbdeedb4eff56a57` | **محدّث بعد Stage 2C.1B — مختبر جزئياً فقط (`Unit3B4TodayScreenTest`)** |
| `app/src/main/java/com/example/presentation/navigation/YawmiShell.kt` | `Modified` (Pre-2C1A + Post-2C1B) | تنفيذ `YawmiMetallicBottomBar` الذهبي المعتم و`NavigationRail` وخلفية `#0D0B08` | `0eb0adbd3662f7a0472a704dc54469f59f1e2cd0fae5d7ee8c826724bb8689ee` | **محدّث بعد Stage 2C.1B — بلا تغطية اختبارية لشكل الشريط الجديد** |
| `app/src/test/java/com/example/MetallicGoldThemeContrastTest.kt` | `Added` (Stage 2A) | اختبارات تباين `Color.kt` و`MetallicGold.kt` و`Theme.kt` | `358b3dd03a534b54e0c13446f89bab0b5dd2eab357b75eae0b8e4ffab144a3ad` | متطابق — **لا يوجد له XML حالي** |
| `app/src/test/java/com/example/YawmiMetallicModifiersTest.kt` | `Added` (Stage 2B.1) | اختبارات معدّلات الحواف والـ WCAG | `d891e72d5a26c7c7fa83d57118a11330e8fbc77b4693f6015ee1f1ade0871eb` | متطابق — **لا يوجد له XML حالي** |
| `app/src/test/java/com/example/YawmiMetallicButtonsTest.kt` | `Added` (Stage 2B.2) | اختبارات أزرار Metallic و`YawmiMetallicFab` | `afb91336924227cba37d9c7302a2e2c71c6e2c2111b45ed4b2f7999fd040585e` | متطابق — **لا يوجد له XML حالي بعد تحديث FAB** |
| `app/src/test/java/com/example/YawmiMetallicCardsAndChipsTest.kt` | `Added` (Stage 2B.3) | اختبارات `YawmiMetallicCard` و`YawmiMetallicFilterChip` | `7a9ba12f224ad0c20f916a4699e996a1a2a00fba667a48c665ad5b7a04cc3ceb` | متطابق — **لا يوجد له XML حالي** |
| `app/src/test/java/com/example/YawmiMetallicProgressTest.kt` | `Added` (Stage 2B.4) | اختبارات `YawmiMetallicProgressRing` | `477ea42ecf27978d5a119fd01899438eba5fd370c1654b1370d4eebf6138b819` | متطابق — **لا يوجد له XML حالي** |
| `app/src/test/java/com/example/Unit2C1ADailyProgressCardTest.kt` | `Added` (Pre-Sync / Stage 2C.1A) | اختبار موضع ونسبة `DailyProgressCard` ولون القرص | `bf5d2878dc69602faaa2270952b730819a6061f05768c4322dd5e4dce974e5c8` | متطابق — **لا يوجد له XML حالي** |
| الملفات المحمية (`Type.kt`، `Shapes.kt`، `TodayViewModel.kt`، `TasksScreen.kt`، `CalendarScreen.kt`، `TaskDetailScreen.kt`، `StatsSettingsScreen.kt`، `HabitsGoalsScreen.kt`، `TaskListItemCard.kt`، `TaskEditorSheet.kt`، `TaskEditorScheduleSection.kt`، `YawmiDatabase.kt`، `1.json`، `AndroidManifest.xml`، `app/build.gradle.kts`، `strings.xml`، `themes.xml`، `colors.xml`، `Unit4BCalendarTest.kt`) | `Unchanged` (مقارنة ببصمات 2A/2B/2C1B) | لم تمسها أعمال التصميم الذهبي (باستثناء إصلاحات محرر المهام السابقة لمرحلة التصميم) | مطابقة موثقة في القسم 9 | **UNCHANGED** |

- **الملفات المحذوفة (`Deleted`):** لا يوجد (`0`).

---

## 5. سلامة المعمارية والوظائف (Architecture & Functionality Integrity)

1. **فصل الطبقات (`View` / `ViewModel` / `Domain` / `Data`):**
   - جميع التعديلات البصرية في النسخة الحالية محصورة في طبقة العرض (`ui/theme`، `ui/components`، `TodayScreen.kt`، `YawmiShell.kt`، `CategoryManagerSheet.kt`).
   - لم تتأثر `TodayViewModel` (`811792...`) ولا حالات الاستخدام (`TaskUseCases`, `TaskReminderUseCases`, `TodayDashboardRules`) ولا قاعدة البيانات (`YawmiDatabase` Schema v1 `1.json` بنفس البصمة `5d4840...`).
2. **سلامة التنقل والتوجيه (`Navigation Compose`):**
   - `YawmiShell.kt` يحافظ على التوجيه النوعي الآمن (`TodayRoute`, `TasksRoute`, `CalendarRoute`, `HabitsGoalsRoute`, `StatsSettingsRoute`, `TaskDetailRoute`) مع `saveState = true` و`restoreState = true` و`launchSingleTop = true` و`pendingOpenTaskId` من الإشعارات، كما يحافظ على جميع وسوم الاختبار `nav_*`.
3. **اتساق نظام التصميم (`Design System Debt / Warning`):**
   - **تجاوز المكونات المشتركة (Fragmentation):**
     - `MetricChipCard` و`YawmiMetallicSectionCard` لم تعد تستخدم `YawmiMetallicCard` ولا `YawmiMetallicModifiers` (بعد التراجع عن `opaqueMetallicCardSurface` وتطوير رسم مستقل داخل `TodayScreen.kt`).
     - `YawmiMetallicButton` و`YawmiMetallicOutlinedButton` و`YawmiMetallicFilterChip` معزولة حالياً في طبقة `ui/components` دون أي استخدام إنتاجي (`0` استدعاءات في `app/src/main/`).
     - القيم السداسية للذهب عيار 24 قيراطاً (`#7B5412`، `#8B5F14`، `#8F6216`، `#9E6F1A`، `#C9982C`، `#F0C64C`، `#F7E292`، `#FFF4C8`، `#FFF5CC`) ودالة رسم البريق (`drawPinpointGlint` / `drawFabPinpointGlint` / `drawNavPinpointGlint`) مكررة حرفياً في 3 ملفات (`TodayScreen.kt` و`YawmiMetallicFab.kt` و`YawmiShell.kt`)، مع تكرار ألوان أوبسيديان الداكنة `#0D0B08` خارج `Color.kt`.
     - بقية الشاشات (`TasksScreen`، `CalendarScreen`، `TaskDetailScreen`، `HabitsGoalsScreen`، `StatsSettingsScreen`) ما زالت بلغة بصرية لم تعتمد الترقية المعدنية بعد، ما يخلق تفاوتاً بصرياً بين شاشة `Today` + الشريط السفلي وبقية شاشات التطبيق.

---

## 6. تقييم الاستقرار وتأثير الانحدار (Stability & Regression Impact Assessment)

| محور التقييم | الحكم | التفاصيل والأدلة الموضوعية |
|---|---|---|
| **الاستقرار العام والتجميع** | **PASS** | التجميع الكامل (`assembleDebug`) منتج بحزمة APK صالحة وموقّعة بعد آخر مزامنة. جميع مسارات البيانات والحالات وإشعارات النظام لم تُمس. |
| **التوافق الاتجاهي (`RTL / LTR`)** | **PASS** | تم التحقق من الكود: جميع التدرجات القطرية ومنحنيات `cubicTo` ومواضع الميدالية ونقاط البريق في `DailyProgressCard` و`MetricChipCard` و`YawmiMetallicSectionCard` و`YawmiMetallicFab` و`YawmiMetallicBottomBar` تعكس إحداثيات `startX`/`endX` عند `LayoutDirection.Rtl`، كما يستخدم زر «عرض الكل» `Icons.AutoMirrored.Rounded.KeyboardArrowRight`. |
| **التباين وإتاحة الوصول (`WCAG 2.1 AA`)** | **WARNING** | - **نقاط القوة:** نص النسبة في الميدالية (`#F7E7A1` على `#0C0C0C` = `15.74:1` داكن، وعلى `#2C2412` = `12.35:1` فاتح)؛ شارة `TodayLiveStatusPill` داكنة (`13.71:1`)؛ تبويبات الشريط السفلي غير النشطة داكنة (`16.13:1` أيقونة و`12.53:1` نص) وفاتحة (`5.70:1+`)؛ بطاقات الإحصائيات الداكنة (`6.42–8.29:1`).<br>- **نقاط التحذير (تم قياسها رياضياً من القيم الفعلية):**<br>  1) في `DailyProgressCard`: توقفات `foilBaseBrush` الداكنة (`#7B5412` = `2.80:1`، `#8F6216` = `3.53:1`، `#9E6F1A` = `4.26:1` أمام `GOLD_INK #111111`؛ و`2.42:1` / `3.05:1` / `3.68:1` أمام `#2A1E08`) تقل عن `4.5:1` بسبب إزالة `legibilityScrimBrush`. يعتمد النص في الواقع على وقوع العناوين فوق نطاق المنتصف الساطع (`#C9982C` = `7.20:1`/`6.22:1`، `#F0C64C` = `11.59:1`/`10.01:1`، `#F7E292` = `14.61:1`/`12.62:1`) لكن أي التفاف نصي طويل نحو الحافة الدنيا يواجه تبايناً منخفضاً.<br>  2) في `YawmiMetallicFab` والتبويب النشط في `YawmiMetallicBottomBar`: أطراف تدرج `foilBaseBrush` (`#8B5F14` = `3.37:1`، `#9E6F1A` = `4.26:1`، وحالة الضغط `#7B5412` = `2.80:1`) دون `4.5:1` رغم تمركز الأيقونة فوق المنتصف المضيء (`7.20–14.61:1`).<br>  3) في `MetricChipCard` الوضع الفاتح: `LightOverdue (#C44B37)` على أغمق نقطة عاجية (`#EEE6D4`) يعطي `3.83:1` (وعلى `#FCF8EE` = `4.49:1`)، و`LightSuccess (#2E7D52)` يعطي `4.05:1`–`4.75:1` — هذا يجتاز معيار النص الكبير (`>= 3.0:1` للرقم `18.sp Bold`) لكنه يقل عن `4.5:1` بالنسبة لأيقونة الشارة الصغيرة (`15.dp`) أو أي نص صغير بنفس اللون.<br>  4) في `ImportantPrioritiesSectionCard` الوضع الفاتح: `LIGHT_GOLD_TEXT (#87601E)` (زر «عرض الكل» عند `14.sp` / `labelLarge`) يعطي `4.38:1` فوق الزاوية السفلية-الطرفية `#EDE2C7` (مقارنة بـ `5.28:1` عند `#FCF7EB`). |
| **أهداف اللمس والدلالات (`Touch & Semantics`)** | **PASS** | `YawmiMetallicFab` (`58.dp` + `minimumInteractiveComponentSize`)، بلاطات الشريط السفلي (`minHeight = 56.dp` + `minimumInteractiveComponentSize`)، زر «عرض الكل» (`minimumInteractiveComponentSize`)، ومعالجات النقر في صفوف المهام تلتزم بحد `48.dp`. تم فحص `TodayScreen.kt` و`YawmiShell.kt`: جميع وسوم `testTag` اللازمة للاختبارات محفوظة. |
| **حالة تغطية الاختبارات للتعديلات الأخيرة** | **WARNING** | تغييرات ما بعد `Stage 2C.1B` في `YawmiMetallicFab.kt` و`YawmiShell.kt` و`TodayScreen.kt` **لم تخضع بعد لتشغيل موثق بملفات XML** لحزم `Unit2C1ADailyProgressCardTest` و`YawmiMetallicButtonsTest` و`MetallicGoldThemeContrastTest` و`Phase1FoundationTest` (تغطي التنقل وFAB). كما أن `Unit2C1ADailyProgressCardTest` يفحص فقط `ringDiscColor` و`ringPercentColor` ولا يختبر نقاط `foilBaseBrush` الست المضمنة حالياً. |
| **انحدار `Unit4BCalendarTest`** | **NOT VERIFIED (Excluded)** | مستثنى صراحةً من التشغيل لوجود تعليق مسبق معروف في `CalendarViewModel.rescheduleMidnightTimer` (لم تتغير بصمته). |

---

## 7. تقييم الأداء (Performance Assessment)

| محور الأداء | الحكم | التحليل الفني من الكود |
|---|---|---|
| **الأنيميشن المستمر واستهلاك البطارية** | **PASS** | تم مسح كامل `app/src/main/java/`: **صفر (`0`)** استخدامات لـ `infiniteRepeatable` أو `rememberInfiniteTransition` أو `animate*AsState`. جميع الانعكاسات ونقاط البريق والهالات ثابتة (Static) ولا تستهلك دورات GPU في الخمول. |
| **تخزين الكائنات (`drawWithCache` و`remember`)** | **PASS** | كل البطاقات و`YawmiMetallicFab` و`YawmiMetallicBottomBar` تستخدم `drawWithCache` لتخزين `Path` و`Brush` و`Stroke` وإعادة الحساب فقط عند تغير الحجم أو اتجاه التخطيط، مع قراءة `collectIsPressedAsState()` محلياً عند التفاعل فقط. |
| **كثافة الطبقات والرسم (`Overdraw & Path Clipping`)** | **WARNING** | - `DailyProgressCard` يرسم خلفية `YawmiMetallicCard(GOLD_ACCENTED)` بالكامل ثم يرسم فوقها `foilBaseBrush` معتمة (رسم طبقة إضافية غير مرئية)، يتبعها داخل `Box` الرئيسي + الميدالية + حلقة التقدم أكثر من `18` عملية رسم تشمل `clipPath` و`RadialGradient` و`SweepGradient`.<br>- في `YawmiMetallicBottomBar`: تُبنى `5` عناصر `MutableInteractionSource` وفرش مستقلة للتبويب النشط، وتُعاد حسابات `drawWithCache` فقط عند تغيير التبويب أو الضغط (تكلفة مقبولة في الشريط الثابت).<br>- في القوائم الطويلة مع وجود `clipPath` على الأجهزة متوسطة الأداء، يُوصى مستقبلاً بإزالة التغليف المكرر لـ `YawmiMetallicCard` داخل `DailyProgressCard` والاكتفاء بحاوية `Surface` واحدة لتقليل Overdraw. |

---

## 8. نتائج البناء والاختبارات (Build & Test Results)

### أ. مخرجات البناء الحالية على القرص
- **الحزمة (`APK`):** `app/build/outputs/apk/debug/app-debug.apk`
  - **الحجم:** `20,855,827` بايت
  - **توقيت البناء:** `2026-11-29T01:27:22.620733Z` (**أحدث من آخر تعديل في الشفرة المصدريّة بتاريخ `2026-11-29T01:16:25Z`**)
  - **`SHA-256`:** `031bf4e45901d7d99da84c6911fb2bfccbd28dddf13ad510aada8d2f17e341c5`

### ب. نتائج الاختبارات الحالية الموثقة بملفات XML على القرص (`2026-11-29T01:22–01:25Z`)
تقرير HTML الرئيسي: `app/build/reports/tests/testDebugUnitTest/index.html` (إجمالي التقرير الحالي: **63 اختباراً، 0 فشل، 0 أخطاء، 0 متخطّى، 100% نجاح خلال `3m19.05s`** موزعة على **11 ملف XML**):

| حزمة الاختبار (`Test Suite`) | عدد الاختبارات | PASS | FAIL | ERROR | SKIP | المدة (`s`) | توقيت XML (UTC) |
|---|---:|---:|---:|---:|---:|---:|---|
| `com.example.Unit3B1EditorAndCategoryTest` | 4 | 4 | 0 | 0 | 0 | `20.586s` | `2026-11-29T01:22:03.730Z` |
| `com.example.Unit3B2TasksScreenTest` | 3 | 3 | 0 | 0 | 0 | `15.590s` | `2026-11-29T01:22:25.573Z` |
| `com.example.Unit3B3TaskDetailTest` | 5 | 5 | 0 | 0 | 0 | `17.709s` | `2026-11-29T01:22:42.413Z` |
| `com.example.Unit3B4TodayScreenTest` | 4 | 4 | 0 | 0 | 0 | `18.281s` | `2026-11-29T01:23:01.714Z` |
| `com.example.Unit4A2D3DBatch1HardeningTest` | 9 | 9 | 0 | 0 | 0 | `16.732s` | `2026-11-29T01:23:21.198Z` |
| `com.example.Unit4A2D3DBatch2ADef04E2ETest` | 3 | 3 | 0 | 0 | 0 | `10.711s` | `2026-11-29T01:23:39.093Z` |
| `com.example.Unit4A2D3DBatch2ADef04ViewModelTest` | 5 | 5 | 0 | 0 | 0 | `13.565s` | `2026-11-29T01:23:52.120Z` |
| `com.example.Unit4A2D3DEndToEndIntegrationTest` | 7 | 7 | 0 | 0 | 0 | `21.833s` | `2026-11-29T01:24:06.891Z` |
| `com.example.Unit4A2D3TaskDetailRecurrenceTest` | 5 | 5 | 0 | 0 | 0 | `17.879s` | `2026-11-29T01:24:29.971Z` |
| `com.example.Unit4A2D3TaskDetailRemindersTest` | 8 | 8 | 0 | 0 | 0 | `18.120s` | `2026-11-29T01:24:49.073Z` |
| `com.example.Unit4A2DScheduleAndDurationTest` | 10 | 10 | 0 | 0 | 0 | `12.675s` | `2026-11-29T01:25:08.422Z` |
| **الإجمالي الحالي الموثق على القرص (11 حزمة)** | **63** | **63** | **0** | **0** | **0** | **`3m19.05s`** | `2026-11-29T01:25:21Z` |

*(ملاحظة على المجلدات:* يوجد أيضاً مجلد HTML متبقي لـ `com.example.Unit4A2DTimePickerAndEditorTest` بتوقيت `01:25:21Z` ولكن لا يوجد له ملف `TEST-*.xml` حالي في `test-results/testDebugUnitTest/`).*

### ج. الحزم التي لا توجد لها ملفات XML حالية على القرص (مقارنة بالسابق)
1. **`21` حزمة اختبار وحدة لم تُنفّذ أو تم مسح ملفات XML الخاصة بها عند الجولة الجزئية الأخيرة (`01:22–01:25Z`):**
   - **ذات صلة مباشرة بالتصميم الذهبي والشاشة والتنقل (`8` حزم):** `MetallicGoldThemeContrastTest` (آخر نتيجة مسجلة قبل المزامنة كانت `6/6` في تقرير `Stage2C1B`)، `Unit2C1ADailyProgressCardTest` (كان `3/3` قبل المزامنة)، `YawmiMetallicButtonsTest` (كان `4/4` **قبل تحديث `YawmiMetallicFab.kt` الجديد**)، `YawmiMetallicCardsAndChipsTest` (كان `3/3`)، `YawmiMetallicModifiersTest` (كان `5/5`)، `YawmiMetallicProgressTest` (كان `5/5`)، `Phase1FoundationTest` (كان `6/6` ويغطي `nav_*` و`fab_quick_add`)، و`Unit3B4TodayLifecycleAndTimeTest` (كان `7/7`).
   - **حزم القواعد والخدمات (`13` حزمة):** `ExampleUnitTest` (`1/1` سابقاً)، `ExampleRobolectricTest` (`1/1` سابقاً)، `Phase2PersistenceTest` (`12/12`)، `Unit3ATaskPersistenceTest` (`1/1`)، `Unit3ATaskRulesTest` (`6/6`)، `Unit3B2TaskQueryRulesTest` (`3/3`)، `Unit3B4TodayDashboardRulesTest` (`3/3`)، `Unit4A2AOutboxDispatcherTest` (`20/20`)، `Unit4A2BNotificationDeliveryTest` (`14/14`)، `Unit4A2CSystemReconciliationTest` (`16/16`)، `Unit4A2DTimePickerAndEditorTest` (`6/6` قبل جولة 01:22)، `Unit4ATaskSyncAndRulesTest` (`10/10`)، و`Unit4ATimeAndDstTest` (`5/5`).
2. **الحزم المستثناة أو غير القابلة للتنفيذ في البيئة:**
   - **`Unit4BCalendarTest` (`EXCLUDED`):** لم يُشغّل عمداً لوجود تعليق مسبق معروف في `CalendarViewModel`.
   - **`app/src/androidTest/java/com/example/ExampleInstrumentedTest.kt` (`NOT EXECUTED`):** لم يُشغّل لعدم توفر Android Emulator أو ADB في حاوية البناء.

---

## 9. جدول سلامة البصمات (`SHA-256 Integrity Table`)

| مسار الملف | بصمة Stage 2A / 2B / 2C1B الموثقة | بصمة القرص الحالية (`2026-11-29`) | الحالة والملاحظة |
|---|---|---|---|
| `Color.kt` (`ui/theme/`) | `b33a4bd651e1ef884e04e99c9e522f697bae8960841d8b1610f3fbedf99b5636` (Stage 2A) | `b33a4bd651e1ef884e04e99c9e522f697bae8960841d8b1610f3fbedf99b5636` | **MATCH (2A–2C1B)** |
| `MetallicGold.kt` (`ui/theme/`) | `ae667c1e1f4840718dd8f450ee9c28455ba684778c1042261ce90b1192087982` (Stage 2A) | `ae667c1e1f4840718dd8f450ee9c28455ba684778c1042261ce90b1192087982` | **MATCH (2A–2C1B)** |
| `Theme.kt` (`ui/theme/`) | `efc11ffc93f724b55f51252b0cd7df1547ed98b796be4d57f4c953b627b20221` (Stage 2A) | `efc11ffc93f724b55f51252b0cd7df1547ed98b796be4d57f4c953b627b20221` | **MATCH (2A–2C1B)** |
| `Type.kt` (`ui/theme/`) | `bd4e876c6ddf2567b61b190e9cab90ebd5ed9bd0bec03e3aaa304f62621c2ddc` (Stage 2A) | `bd4e876c6ddf2567b61b190e9cab90ebd5ed9bd0bec03e3aaa304f62621c2ddc` | **MATCH (UNCHANGED)** |
| `Shapes.kt` (`ui/theme/`) | `61cdc0ea1f9a18549135db112f0081ced7de45b02f40e68f5a5d3ab3434715ed` (Stage 2A) | `61cdc0ea1f9a18549135db112f0081ced7de45b02f40e68f5a5d3ab3434715ed` | **MATCH (UNCHANGED)** |
| `YawmiMetallicModifiers.kt` | `7aab97a931e673dea49e7abc84d612f044eef074c62fbfc2e3ff77b5cb17d763` (Stage 2B) | `7aab97a931e673dea49e7abc84d612f044eef074c62fbfc2e3ff77b5cb17d763` | **MATCH (2B–2C1B)** |
| `YawmiMetallicCard.kt` | `60d39104f017842b1fd00b5366c5e20bd6eccf328f71ff9b0bf362ab50a9dd9a` (Stage 2B) | `60d39104f017842b1fd00b5366c5e20bd6eccf328f71ff9b0bf362ab50a9dd9a` | **MATCH (2B–2C1B)** |
| `YawmiMetallicChip.kt` | `381ba0e2956faa4c946f3f26aa5a5c0f6e9667dc52640460b17bd6d1d40ed909` (Stage 2B) | `381ba0e2956faa4c946f3f26aa5a5c0f6e9667dc52640460b17bd6d1d40ed909` | **MATCH (2B–2C1B)** |
| `YawmiMetallicButton.kt` | `a5b4f7e7fa094ea3c44715613bbf318614f664ef2ed3d0e5274e994c231d35eb` (Stage 2B) | `a5b4f7e7fa094ea3c44715613bbf318614f664ef2ed3d0e5274e994c231d35eb` | **MATCH (2B–2C1B)** |
| `YawmiMetallicProgress.kt` | `f61c459db707a2a20ae440adc565a53860ad11183932c0ccd827356be8b21985` (Stage 2B.4) | `f61c459db707a2a20ae440adc565a53860ad11183932c0ccd827356be8b21985` | **MATCH (2B.4–2C1B)** |
| `YawmiMetallicFab.kt` | `07f4e4e28115ae92839ccf0df7c01cb97fe18f81569ef3805017042e0ecbd0d6` (Stage 2B/2C1B) | `47d0118ed6263cc9a51d684b2a4c3a64bcd849572ac1854be7e704782d02f346` | **CHANGED (Post-2C1B Sync)** |
| `TodayScreen.kt` | `18df24...` (2A) → `3cdec0...` (2C1A) → `8f9c4255ca16f474681703a815215debd7a6cda520f6b54dd5843a775608c532` (2C1B) | `b2b8332053b82c82340052f4c2f5c7e431742f0e9c4bfe5afbdeedb4eff56a57` | **CHANGED (Post-2C1B Sync)** |
| `YawmiShell.kt` | `b5b31e...` (2A) → `a036de1430821c8ffe80342c3943ba71a7cd1ba7c7de9f66e86e14e270fceffa` (2C1A/2C1B) | `0eb0adbd3662f7a0472a704dc54469f59f1e2cd0fae5d7ee8c826724bb8689ee` | **CHANGED (Post-2C1B Sync)** |
| `CategoryManagerSheet.kt` | `c88eb2...` (2A) → `c5b648eb5fd0e426b987030148ab221de4499bb04215f469269860d5cc3af4a8` (2B.1/2C1A) | `c5b648eb5fd0e426b987030148ab221de4499bb04215f469269860d5cc3af4a8` | **MATCH (2B.1–2C1A)** |
| `TodayViewModel.kt` | `81179297dd6b841127acf2fb3644af6ea689cf60d4ffb311083e5b41f95579ee` (2C1A/2C1B) | `81179297dd6b841127acf2fb3644af6ea689cf60d4ffb311083e5b41f95579ee` | **MATCH (UNCHANGED)** |
| `TasksScreen.kt` | `22001aa9e909d52da3e03c8b67fc073b659ba4064e4622b2deb0cccbc04b625f` (2A–2C1B) | `22001aa9e909d52da3e03c8b67fc073b659ba4064e4622b2deb0cccbc04b625f` | **MATCH (UNCHANGED)** |
| `CalendarScreen.kt` | `0d830ffc1f8370d2269ee2fccd14393cf17dadb9eb0d56c580492d1306ae0b08` (2A–2C1B) | `0d830ffc1f8370d2269ee2fccd14393cf17dadb9eb0d56c580492d1306ae0b08` | **MATCH (UNCHANGED)** |
| `TaskDetailScreen.kt` | `3adaa04ee84aebf2641a43989c1504492d735b0d16ccf4eb7bc5029cf2173eee` (2A–2C1A) | `3adaa04ee84aebf2641a43989c1504492d735b0d16ccf4eb7bc5029cf2173eee` | **MATCH (UNCHANGED)** |
| `TaskListItemCard.kt` | `0ced1e8fc58a4092103083cc223593360e38407d82b84743ec86a51348a3c670` (2C1A) | `0ced1e8fc58a4092103083cc223593360e38407d82b84743ec86a51348a3c670` | **MATCH (UNCHANGED)** |
| `TaskEditorSheet.kt` | `0f57c66c801f9845b2ffd130004ca19968af8598a904767936312652ca78ba96` (2A) | `0f57c66c801f9845b2ffd130004ca19968af8598a904767936312652ca78ba96` | **MATCH (UNCHANGED)** |
| `StatsSettingsScreen.kt` | `acdc91320c13ad0a502192e123b9be3db817b3b5bb8f640bdbf8bf5632a7076f` (2A) | `acdc91320c13ad0a502192e123b9be3db817b3b5bb8f640bdbf8bf5632a7076f` | **MATCH (UNCHANGED)** |
| `YawmiDatabase.kt` & `1.json` | `d49cf3...` & `5d4840...` (2A–2C1B) | `d49cf3dbc2534a39176fc0414d9ed876b9842881877b24d5f088cb19ace952f5` & `5d4840ee4df4b67c8c3a896b674eb25e5e8ad92d06a2e1b6a346d7bcb551f241` | **MATCH (UNCHANGED)** |
| `AndroidManifest.xml` & `app/build.gradle.kts` | `bb343a...` & `4391a2...` (2A) | `bb343ae2d5f85de72c8175e166fa53373be086441500fa05c12cf575876c2a14` & `4391a256749baa2f32b7b61517324f936e79f5f4541a6ee2ed79a4b156e589a0` | **MATCH (UNCHANGED)** |
| `Unit4BCalendarTest.kt` | `bc2c3105f22334dc78ad2640cf19a683149799df1edc03ee4d913938535ca51f` (2A) | `bc2c3105f22334dc78ad2640cf19a683149799df1edc03ee4d913938535ca51f` | **MATCH (UNCHANGED)** |
| اختبارات Metallic & Today الستة (`MetallicGoldThemeContrastTest`, `YawmiMetallic*`, `Unit2C1A*`, `Unit3B4TodayScreenTest`) | مطابقة 100% لبصمات Stage 2A/2B/2C1B | مطابقة حرفياً (ذُكرت البصمات الفردية في القسم 4) | **MATCH (UNCHANGED)** |

*(ملاحظة: تقارير ما قبل المزامنة لم تسجل بصمات `HabitsGoalsScreen.kt` أو `MainActivity.kt` أو `YawmiRoutes.kt` قبل أعمال التصميم، لذا ذُكرت بصماتها الحالية في سجلات التدقيق دون افتراض قيم تاريخية غير مسجلة لها).*

---

## 10. التحقق البصري (Visual Verification)

- **الوضع الفعلي في بيئة التنفيذ السحابية:**
  - **لا يوجد محاكي Android Emulator أو ADB (`adb devices` غير متاح / فارغ)** داخل حاوية التنفيذ هذه، وبالتالي **لم يتم إجراء أي تشغيل مرئي حي أو التقاط لقطات شاشة بعد آخر بناء للنسخة الحالية (`2026-11-29T01:27:22Z`)**.
  - الصور الموجودة في `public/assets/aistudio/` هي **أصول مرجعية ساكنة سابقة موجودة ضمن ملفات المستودع (`01:15–01:16Z`)** وليست لقطات شاشة حية ملتقطة من `app-debug.apk` الأخير.
- **ما تم التحقق منه كودياً:** تم تدقيق هندسة الرسم، حسابات الألوان، حدود القص `clipPath`، وإحداثيات RTL/LTR و`elevation` في جميع ملفات التصميم قراءةً مباشرةً من القرص. المعاينة البصرية بالبكسل على Dark وLight وRTL وLTR يجب أن تتم عبر Streaming Emulator لدى المستخدم.

---

## 11. المشكلات والقيود المعروفة (Known Issues & Limitations)

1. **غياب تغطية XML حديثة لحزم التصميم والشاشات بعد تحديث `TodayScreen` و`YawmiMetallicFab` و`YawmiShell`:** يوجد `21` اختباراً بلا ملفات XML حالية على القرص (بما فيها `YawmiMetallicButtonsTest` و`Unit2C1ADailyProgressCardTest` و`MetallicGoldThemeContrastTest` و`Phase1FoundationTest` و`Unit3B4TodayLifecycleAndTimeTest`).
2. **فجوة تباين محتملة في أطراف تدرجات 24k وفي الوضع الفاتح:**
   - إزالة `legibilityScrimBrush` من `DailyProgressCard` يترك أطراف التدرج (`#7B5412`، `#8F6216`، `#9E6F1A`) بنسبة `2.42:1`–`4.26:1`، كما يظل `Unit2C1ADailyProgressCardTest` لا يفحص نقاط `foilBaseBrush` المضمنة.
   - في `MetricChipCard` الفاتح، `LightOverdue (#C44B37)` (`3.83:1`–`4.49:1`) و`LightSuccess (#2E7D52)` (`4.05:1`–`4.75:1`) لا يحققان `4.5:1` للأيقونات المصغرة أو النصوص الصغيرة فوق الخلفيات العاجية، و`LIGHT_GOLD_TEXT` فوق `#EDE2C7` في بطاقة الأولويات يعطي `4.38:1`.
3. **مكونات معدنية غير مستخدمة وتكرار الكود:**
   - `YawmiMetallicButton` و`YawmiMetallicOutlinedButton` و`YawmiMetallicFilterChip` لها **0** استخدامات إنتاجية في شاشات التطبيق.
   - تدرجات 24k الذهبية و`draw*PinpointGlint` مكررة في 3 ملفات بألوان hex ثابتة بدلاً من سحبها من `Color.kt`/`MetallicGold.kt`.
   - `DailyProgressCard` يغلف خلفية `YawmiMetallicCard(GOLD_ACCENTED)` ثم يرسم فوقها `foilBaseBrush` معتمة (رسم مكرر).
   - تفاوت بصري بين واجهة `Today` + الشريط السفلي المعدنية وبقية الشاشات (`Tasks`، `Calendar`، `TaskDetail`، `HabitsGoals`، `StatsSettings`) غير المربوطة بالنظام المعدني.
4. **مشكلة `Unit4BCalendarTest` القائمة مسبقاً:** الحزمة معزولة بسبب حلقة إعادة الجدولة اللانهائية في `CalendarViewModel.rescheduleMidnightTimer` أثناء اختبارات `runTest`.
5. **غياب الاختبار البصري الحي و`androidTest`:** لا يمكن التحقق بالبكسل أو تشغيل `ExampleInstrumentedTest` داخل حاوية البناء السحابية.

---

## 12. التوصية النهائية والحكم المعتمد (Final Recommendation & Verdict)

### الإجابة الصريحة على المحاور الأربعة المطلوبة:

1. **هل الهوية البصرية لـ `Real Metallic Gold` مكتملة؟**
   - **جزئياً / مكتملة على الواجهة الرئيسية وهيكل التنقل فقط:** الهوية البصرية الذهبية عيار 24 قيراطاً مكتملة ومصقولة هندسياً داخل `TodayScreen` (بطاقة الإنجاز، الإحصائيات، الأولويات، الجدول القادم، FAB) و`YawmiShell` (`YawmiMetallicBottomBar` و`NavigationRail`)، ولكنها **غير مكتملة على مستوى التطبيق ككل** لأن بقية الشاشات (`TasksScreen`، `CalendarScreen`، `TaskDetailScreen`، `HabitsGoalsScreen`، `StatsSettingsScreen`) ما زالت على أسطح Material 3 القياسية وتترك المكونات المشتركة (`YawmiMetallicButton`، `YawmiMetallicOutlinedButton`، `YawmiMetallicFilterChip`) غير مستخدمة.

2. **هل البنية الوظيفية والمعمارية سليمة؟**
   - **نعم، سليمة وظيفياً مع دين هندسي محدود في طبقة UI:** فصل الطبقات، قاعدة البيانات Room Schema v1، قواعد الجدولة والتذكير، التنقل عبر Navigation Compose، وتوزيع مهام `TodayViewModel` لم تتضرر على الإطلاق. التحفّظ الوحيد هو **ازدواجية رسم الذهب عيار 24 في 3 ملفات** وتغليف `YawmiMetallicCard` داخل `DailyProgressCard` مع إخفاء خلفيته.

3. **هل توجد أي مخاطر استقرار متبقية؟**
   - **توجد مخاطر منخفضة إلى متوسطة قابلة للاحتواء وتحتاج إغلاقاً:**
     1) **نقص تغطية XML الحالية:** مرور `21` حزمة (منها `YawmiMetallicButtonsTest` و`Unit2C1ADailyProgressCardTest` و`Phase1FoundationTest`) دون ملفات XML بعد آخر تعديل على `YawmiMetallicFab` و`YawmiShell` و`TodayScreen`.
     2) **خطر تباين `WCAG` الطرفي** في `DailyProgressCard` (عند التفاف النص الطويل على حافة `#8F6216`/`#7B5412`) وفي شارات `MetricChipCard` الفاتح (`3.83:1`–`4.38:1`).
     3) **عدم التحقق بالبكسل على محاكي حي** للشكل النهائي في Dark/Light وRTL/LTR.
     4) **استمرار استثناء `Unit4BCalendarTest`** في بيئة اختبارات `runTest`.

4. **هل يمكن اعتماد النسخة الحالية كـ Design Baseline نهائي أم توجد خطوة أخيرة محددة؟**
   - **تُعتمد كـ `Baseline` ممتاز لشاشة اليوم والهيكل (`TodayScreen` + `YawmiShell` + `YawmiMetallicFab`) *بعد* تنفيذ 3 خطوات تحقق وإغلاق قصيرة ومحددة، وليس قبلها كـ Baseline نهائي للتطبيق بالكامل:**
     1. **التحقق البصري المباشر** من المستخدم عبر Streaming Emulator لحزمة `app-debug.apk` الحالية في الوضعين **الداكن والفاتح** وباللغتين **العربية (`RTL`) والإنجليزية (`LTR`)**.
     2. **تشغيل جولة التحقق الاختباري الكاملة للوحدات غير المشمولة حديثاً** (الـ 21 حزمة المستثنى منها `Unit4BCalendarTest`) بعد تعديلات `YawmiMetallicFab` و`YawmiShell` و`TodayScreen` لضمان تسجيل `XML` محدثة `100%`.
     3. **(اختياري للارتقاء بالجودة النهائية قبل تعميم التصميم على بقية الشاشات):** توحيد لوحة 24k ودوال البريق في `MetallicGold.kt`، معالجة التباين الطرفي في الوضع الفاتح / جيب النص في `DailyProgressCard`، وتوسيع التغطية لتشمل `Tasks`/`Calendar`/`TaskDetail`.
