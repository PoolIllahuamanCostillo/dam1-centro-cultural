# Ayuda rápida de Thymeleaf

## Recorrer una colección

```html
<article th:each="elemento : ${elementos}">
    <h2 th:text="${elemento.nombre}">Nombre</h2>
</article>
```

## Enlaces dinámicos

```html
<a th:href="@{/elementos/{id}(id=${elemento.id})}">Ver</a>
```

## Formulario asociado a un objeto

```html
<form th:action="@{/elementos}" th:object="${elemento}" method="post">
    <input th:field="*{nombre}">
</form>
```

## Select dinámico

```html
<select th:field="*{categoriaId}">
    <option value="">Selecciona</option>
    <option th:each="categoria : ${categorias}"
            th:value="${categoria.id}"
            th:text="${categoria.nombre}">
    </option>
</select>
```

## Mostrar condicionalmente

```html
<div th:if="${mensaje}" th:text="${mensaje}"></div>
```
