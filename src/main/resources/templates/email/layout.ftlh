<#--
  Общая рамка письма. Вёрстка табличная, стили инлайновые: почтовые клиенты
  не поддерживают внешние стили и большую часть CSS-раскладки.
  Цвета — из frontend/src/app/providers/ui/theme/palette.ts.
-->
<#macro page title>
<!DOCTYPE html>
<html lang="ru">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>${title}</title>
</head>
<body style="margin:0;padding:0;background-color:#F4F5F7;">
<table role="presentation" width="100%" cellpadding="0" cellspacing="0" border="0"
       style="background-color:#F4F5F7;">
    <tr>
        <td align="center" style="padding:32px 16px;">
            <table role="presentation" width="100%" cellpadding="0" cellspacing="0" border="0"
                   style="max-width:560px;background-color:#FFFFFF;border:1px solid #E6E8EC;border-radius:12px;">
                <tr>
                    <td style="padding:24px 32px;border-bottom:1px solid #E6E8EC;font-family:Arial,sans-serif;
                               font-size:18px;font-weight:bold;color:#17171E;">
                        Хекслет&nbsp;<span style="color:#116EF5;">Карьера</span>
                    </td>
                </tr>
                <tr>
                    <td style="padding:32px;font-family:Arial,sans-serif;font-size:16px;line-height:24px;
                               color:#4A4F59;">
                        <#nested>
                    </td>
                </tr>
                <tr>
                    <td style="padding:16px 32px 24px;font-family:Arial,sans-serif;font-size:12px;line-height:18px;
                               color:#9AA0AB;">
                        Это автоматическое письмо, отвечать на него не нужно.
                    </td>
                </tr>
            </table>
        </td>
    </tr>
</table>
</body>
</html>
</#macro>

<#macro button url label>
<table role="presentation" cellpadding="0" cellspacing="0" border="0" style="margin:24px 0;">
    <tr>
        <td style="border-radius:8px;background-color:#116EF5;">
            <a href="${url}"
               style="display:inline-block;padding:12px 24px;font-family:Arial,sans-serif;font-size:16px;
                      font-weight:bold;color:#FFFFFF;text-decoration:none;">${label}</a>
        </td>
    </tr>
</table>
</#macro>
