# NeoDeck

Личный Android-мультитул под **iQOO Neo 10** (OriginOS, Android 17).
Идеи и часть кода — из [Dolphy](https://github.com/unvoiddd/Dolphy-App) (GPL-3.0),
но меню своё и набор модулей заточен под конкретный телефон.

## Меню

```
🐬 NeoDeck
├─ Пульт
│  ├─ ИК-пульт ТВ        (900+ брендов, 1245 пультов)
│  └─ Избранное
├─ Метки
│  ├─ NFC               (чтение меток)
│  └─ История
├─ Сеть
│  ├─ Сканер LAN        (кто в сети)
│  └─ SmartTV Cast      (скоро)
├─ Эфир
│  ├─ BLE-сканер        (скоро)
│  └─ HID-клавиатура    (скоро)
└─ Устройство
   ├─ Инфо и тесты      (ИК, NFC, BT, USB, датчики)
   └─ Настройки
```

## Что уже работает

- **ИК-пульт**: база Flipper IRDB, парсер `.ir`, протоколы NEC/NECext/NEC42, Samsung32,
  SIRC/SIRC15/SIRC20, RC5/RC5X, RC6, Kaseikyo, Pioneer, RCA, raw. Передача через
  `ConsumerIrManager` (ИК-бластер телефона). Избранные пульты.
- **NFC**: чтение NFC-A/B/F/V, UID, технологии, ATQA/SAK, NDEF (текст и ссылки),
  автоматическая история в SharedPreferences.
- **Сканер LAN**: ping-обход подсети, имена хостов, прогресс, отмена.
- **Инфо об устройстве**: модель, чип, Android, ИК, NFC, Bluetooth, USB OTG, Wi-Fi, датчики.
- **Настройки**: системная/тёмная/светлая тема.

## Что реально может iQOO Neo 10

Проверено на телефоне: ИК-бластер есть, NFC есть (HCE, eSE, MIFARE),
USB OTG есть, BLE есть. Root отсутствует, загрузчик заблокирован.

| Модуль | Статус |
|---|---|
| ИК-пульт | ✅ работает |
| NFC-чтение | ✅ работает |
| LAN-сканер | ✅ работает |
| BLE-сканер | ⏳ в планах |
| HID-клавиатура | ⏳ в планах |
| SmartTV Cast | ⏳ в планах |
| Всё, что требует root | ❌ не будет работать |

## Сборка через GitHub Actions

1. Создай пустой репозиторий на github.com (можно приватный).
2. Залей туда этот проект целиком.
3. Открой вкладку **Actions** → workflow **Build APK** → **Run workflow**
   (или просто сделай push в `main`).
4. Через 5–10 минут открой завершённый запуск и скачай артефакт
   **NeoDeck-debug** (внутри `app-debug.apk`).
5. Установи APK на телефон (разреши установку из неизвестных источников).

Workflow уже лежит в `.github/workflows/build.yml`: JDK 17, Android SDK 35,
`./gradlew assembleDebug`, загрузка APK артефактом.

## Сборка на ПК

```bash
# нужен JDK 17 и Android SDK 35
./gradlew assembleDebug
# APK: app/build/outputs/apk/debug/app-debug.apk
```

Или просто открой папку в Android Studio.

## Структура

```
app/src/main/java/dev/neodeck/app/
├─ MainActivity.kt        точка входа + NFC reader mode
├─ AppPrefs.kt            настройки темы
├─ NavArgs.kt             безопасные аргументы навигации (Base64)
├─ ir/                    ИК: парсер .ir, передатчик, экраны, избранное
├─ nfc/                   NFC: шина событий, история, экраны
├─ net/                   сканер локальной сети
└─ ui/                    меню, тема, общие компоненты, экраны устройства
```

## Дорожная карта

- [ ] BLE-сканер (Android 17: нужны разрешения BLUETOOTH_SCAN/CONNECT)
- [ ] HID-клавиатура по BLE и USB OTG
- [ ] SmartTV Cast (Google Cast / DIAL + локальный HTTP-сервер)
- [ ] NFC-запись и эмуляция через HCE
- [ ] Wi-Fi печать (IPP)
- [ ] Плагины

## Лицензия

GNU GPL v3 (`LICENSE`). ИК-база: Flipper-IRDB, упакована в Dolphy.
Кодирование ИК-протоколов адаптировано из Dolphy (unvoiddd/Dolphy-App).
