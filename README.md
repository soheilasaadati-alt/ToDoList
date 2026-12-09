# ToDoList (کارهای من - ToDo شمسی)

اپ اندروید لیست کارها با تاریخ شمسی.

## امکانات
- افزودن / ویرایش / حذف کار (عنوان، جزئیات، اولویت، تاریخ سررسید شمسی)
- تیک «انجام شد» + نوشتن توضیح
- «انجام نشد» + نوشتن دلیل/توضیح (هر زمان می‌شود وضعیت و توضیح را عوض کرد)
- فیلتر: همه / در انتظار / انجام شد / انجام نشد، با تعداد هر کدام
- جستجو در عنوان، جزئیات و توضیحات
- نمایش سررسید گذشته با رنگ قرمز، «امروز/فردا/N روز دیگر»
- پاک‌کردن یکجای کارهای انجام‌شده
- ذخیره آفلاین روی گوشی (Room)، راست‌به‌چپ، ارقام فارسی

## ساخت APK با GitHub (بدون نصب Android Studio)
1. در github.com یک Repository جدید بساز (مثلاً `ToDoList`).
2. داخل پوشه پروژه:
   ```
   git init
   git add .
   git commit -m "first version"
   git branch -M main
   git remote add origin https://github.com/USERNAME/ToDoList.git
   git push -u origin main
   ```
3. در GitHub به تب **Actions** برو؛ workflow با نام «Build APK» خودکار اجرا می‌شود (۳ تا ۶ دقیقه).
4. روی اجرای سبز کلیک کن → پایین صفحه در بخش **Artifacts** فایل `ToDoList-apk` را دانلود کن.
5. زیپ را باز کن، `app-debug.apk` را به گوشی بفرست و نصب کن (اجازه «نصب از منبع ناشناس» را بده).

## اجرا با Android Studio
1. Android Studio (نسخه Koala یا جدیدتر) → Open → پوشه پروژه.
2. صبر کن Gradle Sync تمام شود (JDK 17 لازم است؛ همراه Android Studio هست).
3. گوشی را با USB وصل کن (USB debugging روشن) یا Emulator بساز → دکمه Run ▶.

> پروژه فایل Gradle Wrapper ندارد. اگر Android Studio پیشنهاد داد، با Gradle 8.7 sync کن؛
> یا یک‌بار در ترمینال: `gradle wrapper --gradle-version 8.7`
