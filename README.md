# SkyPass для Android

SkyPass — форк [v2rayNG](https://github.com/2dust/v2rayNG/tree/30431ec2c79051c1ee07f2666eae601771ebb31e) 2.4.3 с интерфейсом Google Material 3 Expressive и домашним экраном Indigo. Пакет `com.v2ray.ang.skypass` устанавливается рядом с v2rayNG. Минимальная версия — Android 7.0; для Android TV есть отдельный интерфейс.

## Подключить iShrimp

1. В личном кабинете iShrimp скопируйте ссылку на подписку для клиента, совместимого с v2rayNG.
2. Скопируйте ссылку на устройстве и нажмите **Добавить из буфера** на домашнем экране. QR-код сканируется из управления профилями — по нажатию на название **Indigo**.
3. Выберите сервер в шторке, нажмите **Подключить** и разрешите Android создать VPN-соединение. Повторное нажатие отключает соединение. Новые подписки добавляются в разделе **Подписки** меню управления профилями.

Личная ссылка вводится на устройстве. Профили и токены хранятся в приватных данных приложения. Google Material 3 Expressive применяется через общую Compose-тему в `ui/mobile/compose/Theme.kt`. Она поддерживает светлый и тёмный режимы и системные динамические цвета на Android 12 и новее.

## Домашний экран

При запуске открывается экран Indigo: кнопка подключения на графическом фоне и строка с текущим сервером. Нажатие на строку или шеврон открывает полноэкранный список серверов с поиском и вкладками подписок; нажатие на название «Indigo» открывает управление профилями и подписками, а пустое состояние предлагает вставить ссылку из буфера или добавить подписку.

Экраны приложения собраны на Compose и Material 3 и находятся в `ui/mobile` и `vm`; для телевизоров используется отдельный интерфейс в `ui/tv`.

## Перенесённые исправления Chumpy

| Изменение | Реализация в SkyPass |
| --- | --- |
| [Разбор SIP002](https://github.com/ChumpyXray/Chumpy/commit/f9f9515) | Декодирование частей логина после разделения, сохранение спецсимволов пароля, нормализация имени шифра и проверка формата. |
| [Массивы ссылок и комментарии](https://github.com/ChumpyXray/Chumpy/commit/e0aa1fa) | Импорт JSON-массивов ссылок, в том числе с комментариями JSONC, из буфера, файла и ответа сервера подписки. |
| [Ключ XUDP](https://github.com/ChumpyXray/Chumpy/commit/005805b) | Случайный 32-байтный ключ на установку. Процессы читают его под файловой блокировкой из каталога Android `noBackupFilesDir`. |
| [Защита резервных копий](https://github.com/ChumpyXray/Chumpy/commit/15a1b74) | Файлы MMKV с данными подписок и служебные конфигурации исключены из автоматических резервных копий Android и переноса на другое устройство. Ручной экспорт доступен в приложении. |

Лицензия исходного проекта — [GPL-3.0](LICENSE). Для адаптированных исправлений Chumpy сохранено [уведомление MIT](LICENSE-Chumpy).

## Сборка

Из корня выполните `git submodule update --init --recursive`. Для базовой ревизии нужен `libv2ray.aar` из [AndroidLibXrayLite v26.11.26](https://github.com/2dust/AndroidLibXrayLite/releases/tag/v26.11.26). Поместите его в `V2rayNG/app/libs/`. Соберите HEV 2.20.0 с помощью `compile-hevtun.sh` и скопируйте каталоги ABI из `libs/` в `V2rayNG/app/libs/`. Версии JDK 21, SDK 37.1 и NDK 30.0.16248370 указаны в [сценарии сборки](.github/workflows/build.yml).

Из `V2rayNG/` запустите `./gradlew :app:assemblePlaystoreDebug :app:testPlaystoreDebugUnitTest` (в Windows — `gradlew.bat`). Для релизного APK используйте `:app:assemblePlaystoreRelease` и подпишите результат Android SDK Build Tools. Для установки обновления поверх предыдущей версии требуется та же подпись.

## История версий

| Версия | Основа | Изменения |
| --- | --- | --- |
| 2.4.3 | v2rayNG `30431ec2` | Синхронизация с upstream: интерфейс Android TV, транспорт xdrive, настройки DNS, пакеты `ui/mobile` и `vm`. |
| 2.4.1 | v2rayNG `740f0bac` | Домашний экран Indigo и выбор сервера из макета Figma. |
| 2.4.0 | v2rayNG `740f0bac` | Material 3 Expressive, исправления Chumpy. |

---

## Документация исходного проекта

### v2rayNG

A V2Ray client for Android, support [Xray core](https://github.com/XTLS/Xray-core) and [v2fly core](https://github.com/v2fly/v2ray-core)

[![API](https://img.shields.io/badge/API-24%2B-yellow.svg?style=flat)](https://developer.android.com/about/versions/lollipop)
[![Kotlin Version](https://img.shields.io/badge/Kotlin-2.4.0-blue.svg)](https://kotlinlang.org)
[![GitHub commit activity](https://img.shields.io/github/commit-activity/m/2dust/v2rayNG)](https://github.com/2dust/v2rayNG/commits/master)
[![CodeFactor](https://www.codefactor.io/repository/github/2dust/v2rayng/badge)](https://www.codefactor.io/repository/github/2dust/v2rayng)
[![GitHub Releases](https://img.shields.io/github/downloads/2dust/v2rayNG/latest/total?logo=github)](https://github.com/2dust/v2rayNG/releases)
[![Chat on Telegram](https://img.shields.io/badge/Chat%20on-Telegram-brightgreen.svg)](https://t.me/v2rayn)

---

## Download / 下载

Download the latest release here:

在这里下载最新版本：

[https://github.com/2dust/v2rayNG/releases](https://github.com/2dust/v2rayNG/releases)

> [!TIP]
> v2rayNG is the mobile version. For the desktop version, please visit the v2rayN \
> v2rayNG 是手机版，电脑版请访问 v2rayN
>
> https://github.com/2dust/v2rayN

---

### Geoip and Geosite

- geoip.dat and geosite.dat files are in `Android/data/com.v2ray.ang/files/assets` (path may differ on some Android device)
- download feature will get enhanced version in this [repo](https://github.com/Loyalsoldier/v2ray-rules-dat) (note: it needs a working proxy)
- latest official [domain list](https://github.com/Loyalsoldier/v2ray-rules-dat) and [ip list](https://github.com/Loyalsoldier/geoip) can be imported manually
- possible to use a third-party dat file in the same folder, like [h2y](https://guide.v2fly.org/routing/sitedata.html#%E5%A4%96%E7%BD%AE%E7%9A%84%E5%9F%9F%E5%90%8D%E6%96%87%E4%BB%B6)

More in our [wiki](https://github.com/2dust/v2rayNG/wiki)

### Geoip 与 Geosite

- geoip.dat 和 geosite.dat 文件位于 `Android/data/com.v2ray.ang/files/assets`（部分设备路径可能不同）
- 下载功能将获取该 [仓库](https://github.com/Loyalsoldier/v2ray-rules-dat) 中的增强版本（注意：此功能需要一个可用的代理）
- 最新官方 [域名列表](https://github.com/Loyalsoldier/v2ray-rules-dat) 和 [IP 列表](https://github.com/Loyalsoldier/geoip) 可手动导入
- 也可在同一文件夹中使用第三方 dat 文件，例如 [h2y](https://guide.v2fly.org/routing/sitedata.html#%E5%A4%96%E7%BD%AE%E7%9A%84%E5%9F%9F%E5%90%8D%E6%96%87%E4%BB%B6)

更多内容请见我们的 [wiki](https://github.com/2dust/v2rayNG/wiki)

---

## Development guide / 开发指南

### Note

- Android project under the V2rayNG folder can be compiled directly in Android Studio, or using the Gradle wrapper. But the v2ray core inside the aar is (probably) outdated.
- The aar can be compiled from the Golang project [AndroidLibV2rayLite](https://github.com/2dust/AndroidLibV2rayLite) or [AndroidLibXrayLite](https://github.com/2dust/AndroidLibXrayLite). For a quick start, read the guides for [Go Mobile](https://github.com/golang/go/wiki/Mobile) and [Makefiles for Go Developers](https://tutorialedge.net/golang/makefiles-for-go-developers/).
- v2rayNG can run on Android Emulators. For WSA, VPN permission needs to be granted via `appops set [package name] ACTIVATE_VPN allow`.

### 提示

- V2rayNG 文件夹下的 Android 项目可直接在 Android Studio 中编译，或使用 Gradle wrapper 编译。但 aar 内置的 v2ray core（可能）已过时。
- aar 可由 Golang 项目 [AndroidLibV2rayLite](https://github.com/2dust/AndroidLibV2rayLite) 或 [AndroidLibXrayLite](https://github.com/2dust/AndroidLibXrayLite) 编译而成。快速入门可参考 [Go Mobile](https://github.com/golang/go/wiki/Mobile) 指南和 [Makefiles for Go Developers](https://tutorialedge.net/golang/makefiles-for-go-developers/)。
- v2rayNG 可在 Android 模拟器上运行。对于 WSA，需要通过 `appops set [package name] ACTIVATE_VPN allow` 授予 VPN 权限。

---


## GPG Verification / GPG 签名校验

Release files are signed with GPG to verify authenticity and integrity, helping prevent mirror, ISP, or CDN hijacking.

发布文件已使用 GPG 签名，可用于校验文件真实性与完整性，预防镜像站、运营商或 CDN 劫持。

### Fingerprint / 公钥指纹

```text
7694 5E9F 3E9A 168F 8070 F195 805D 661C
134D FAF6 8903 C199 463C 31E5 AE90 3AE0
```

---

## Community / 社区

Telegram Group / Telegram 群组：

[https://t.me/v2rayN](https://t.me/v2rayN)

Telegram Channel / Telegram 频道：

[https://t.me/github_2dust](https://t.me/github_2dust)
