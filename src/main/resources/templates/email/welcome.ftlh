<#import "layout.ftlh" as layout>
<@layout.page title="Добро пожаловать в Хекслет Карьеру">
    <h1 style="margin:0 0 16px;font-size:22px;line-height:30px;color:#17171E;">
        <#if name??>${name}, добро пожаловать!<#else>Добро пожаловать!</#if>
    </h1>
    <p style="margin:0 0 16px;">
        Вы зарегистрировались в Хекслет Карьере. Здесь можно вести отклики, готовить резюме
        и доводить поиск работы до оффера.
    </p>
    <@layout.button url=appUrl label="Перейти в Хекслет Карьеру"/>
    <p style="margin:0;font-size:14px;line-height:20px;color:#6A6F7A;">
        Если вы не регистрировались, просто проигнорируйте это письмо.
    </p>
</@layout.page>
