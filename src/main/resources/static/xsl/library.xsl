<?xml version="1.0" encoding="UTF-8"?>
<!--
  Преобразование XML-ответов REST API «Библиотека» в HTML (XSLT 1.0, выполняется браузером).
  Корневые элементы: authors, author, books, book, error.
-->
<xsl:stylesheet version="1.0" xmlns:xsl="http://www.w3.org/1999/XSL/Transform">

    <xsl:output method="html" encoding="UTF-8" indent="yes"
                doctype-system="about:legacy-compat"/>

    <!-- ===== Общий каркас страницы ===== -->

    <xsl:template name="page">
        <xsl:param name="title"/>
        <xsl:param name="content"/>
        <html lang="ru">
            <head>
                <meta charset="UTF-8"/>
                <title><xsl:value-of select="$title"/> — Библиотека</title>
                <link rel="stylesheet" type="text/css" href="/css/style.css"/>
            </head>
            <body>
                <header>
                    <a class="brand" href="/">Библиотека</a>
                    <nav>
                        <a href="/api/authors">Авторы</a>
                        <a href="/api/books">Книги</a>
                    </nav>
                </header>
                <main>
                    <h1><xsl:value-of select="$title"/></h1>
                    <xsl:copy-of select="$content"/>
                </main>
            </body>
        </html>
    </xsl:template>

    <!-- ===== Список авторов ===== -->

    <xsl:template match="/authors">
        <xsl:call-template name="page">
            <xsl:with-param name="title">Авторы</xsl:with-param>
            <xsl:with-param name="content">
                <xsl:choose>
                    <xsl:when test="author">
                        <table>
                            <thead>
                                <tr>
                                    <th>ID</th>
                                    <th>Автор</th>
                                    <th>Год рождения</th>
                                    <th>Страна</th>
                                    <th>Книг</th>
                                </tr>
                            </thead>
                            <tbody>
                                <xsl:for-each select="author">
                                    <tr>
                                        <td><xsl:value-of select="id"/></td>
                                        <td>
                                            <a href="/api/authors/{id}">
                                                <xsl:value-of select="firstName"/>
                                                <xsl:text> </xsl:text>
                                                <xsl:value-of select="lastName"/>
                                            </a>
                                        </td>
                                        <td><xsl:value-of select="birthYear"/></td>
                                        <td><xsl:value-of select="country"/></td>
                                        <td>
                                            <a href="/api/authors/{id}/books">
                                                <xsl:value-of select="booksCount"/>
                                            </a>
                                        </td>
                                    </tr>
                                </xsl:for-each>
                            </tbody>
                        </table>
                    </xsl:when>
                    <xsl:otherwise>
                        <p class="empty">Авторов пока нет.</p>
                    </xsl:otherwise>
                </xsl:choose>
            </xsl:with-param>
        </xsl:call-template>
    </xsl:template>

    <!-- ===== Один автор ===== -->

    <xsl:template match="/author">
        <xsl:call-template name="page">
            <xsl:with-param name="title">
                <xsl:value-of select="firstName"/>
                <xsl:text> </xsl:text>
                <xsl:value-of select="lastName"/>
            </xsl:with-param>
            <xsl:with-param name="content">
                <table class="details">
                    <tr><th>ID</th><td><xsl:value-of select="id"/></td></tr>
                    <tr><th>Имя</th><td><xsl:value-of select="firstName"/></td></tr>
                    <tr><th>Фамилия</th><td><xsl:value-of select="lastName"/></td></tr>
                    <tr><th>Год рождения</th><td><xsl:value-of select="birthYear"/></td></tr>
                    <tr><th>Страна</th><td><xsl:value-of select="country"/></td></tr>
                    <tr><th>Книг</th><td><xsl:value-of select="booksCount"/></td></tr>
                </table>
                <p class="actions">
                    <a href="/api/authors/{id}/books">Книги автора</a>
                    <a href="/api/authors">← Все авторы</a>
                </p>
            </xsl:with-param>
        </xsl:call-template>
    </xsl:template>

    <!-- ===== Список книг (все книги или книги автора) ===== -->

    <xsl:template match="/books">
        <xsl:call-template name="page">
            <xsl:with-param name="title">
                <xsl:choose>
                    <xsl:when test="authorName">
                        <xsl:text>Книги автора: </xsl:text>
                        <xsl:value-of select="authorName"/>
                    </xsl:when>
                    <xsl:otherwise>Книги</xsl:otherwise>
                </xsl:choose>
            </xsl:with-param>
            <xsl:with-param name="content">
                <xsl:choose>
                    <xsl:when test="book">
                        <table>
                            <thead>
                                <tr>
                                    <th>ID</th>
                                    <th>Название</th>
                                    <th>Автор</th>
                                    <th>ISBN</th>
                                    <th>Год издания</th>
                                    <th>Страниц</th>
                                </tr>
                            </thead>
                            <tbody>
                                <xsl:for-each select="book">
                                    <tr>
                                        <td><xsl:value-of select="id"/></td>
                                        <td>
                                            <a href="/api/books/{id}">
                                                <xsl:value-of select="title"/>
                                            </a>
                                        </td>
                                        <td>
                                            <a href="/api/authors/{authorId}">
                                                <xsl:value-of select="authorName"/>
                                            </a>
                                        </td>
                                        <td><xsl:value-of select="isbn"/></td>
                                        <td><xsl:value-of select="publishYear"/></td>
                                        <td><xsl:value-of select="pages"/></td>
                                    </tr>
                                </xsl:for-each>
                            </tbody>
                        </table>
                    </xsl:when>
                    <xsl:otherwise>
                        <p class="empty">Книг пока нет.</p>
                    </xsl:otherwise>
                </xsl:choose>
                <p class="actions">
                    <xsl:if test="authorId">
                        <a href="/api/authors/{authorId}">Об авторе</a>
                    </xsl:if>
                    <a href="/api/authors">← Все авторы</a>
                </p>
            </xsl:with-param>
        </xsl:call-template>
    </xsl:template>

    <!-- ===== Одна книга ===== -->

    <xsl:template match="/book">
        <xsl:call-template name="page">
            <xsl:with-param name="title" select="title"/>
            <xsl:with-param name="content">
                <table class="details">
                    <tr><th>ID</th><td><xsl:value-of select="id"/></td></tr>
                    <tr><th>Название</th><td><xsl:value-of select="title"/></td></tr>
                    <tr>
                        <th>Автор</th>
                        <td>
                            <a href="/api/authors/{authorId}">
                                <xsl:value-of select="authorName"/>
                            </a>
                        </td>
                    </tr>
                    <tr><th>ISBN</th><td><xsl:value-of select="isbn"/></td></tr>
                    <tr><th>Год издания</th><td><xsl:value-of select="publishYear"/></td></tr>
                    <tr><th>Страниц</th><td><xsl:value-of select="pages"/></td></tr>
                </table>
                <p class="actions">
                    <a href="/api/authors/{authorId}">Об авторе</a>
                    <a href="/api/authors/{authorId}/books">Другие книги автора</a>
                    <a href="/api/books">← Все книги</a>
                </p>
            </xsl:with-param>
        </xsl:call-template>
    </xsl:template>

    <!-- ===== Ошибка ===== -->

    <xsl:template match="/error">
        <xsl:call-template name="page">
            <xsl:with-param name="title">
                <xsl:text>Ошибка </xsl:text>
                <xsl:value-of select="status"/>
            </xsl:with-param>
            <xsl:with-param name="content">
                <p class="error"><xsl:value-of select="message"/></p>
                <xsl:if test="details/detail">
                    <ul class="error-details">
                        <xsl:for-each select="details/detail">
                            <li><xsl:value-of select="."/></li>
                        </xsl:for-each>
                    </ul>
                </xsl:if>
                <p class="actions">
                    <a href="/api/authors">К списку авторов</a>
                    <a href="/api/books">К списку книг</a>
                </p>
            </xsl:with-param>
        </xsl:call-template>
    </xsl:template>

</xsl:stylesheet>
