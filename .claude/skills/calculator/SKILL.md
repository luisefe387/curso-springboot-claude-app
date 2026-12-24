---
name: calculator
description: Calculadora para listas de números separados por coma. Muestra un menú para sumar, restar, multiplicar, dividir o promediar los números y da el resultado con la operación completa. Usa este skill siempre que el usuario envíe dos o más números separados por coma, aunque el mensaje no diga nada más ni pida un cálculo - "10, 5, 2", "3,4,5", "-2, 7.5, 100" - y también si ya indica la operación, como "suma 4, 8, 15" o "promedio de 7, 9, 10". No lo uses si los números son parte de otra tarea, como código, datos CSV, coordenadas, puertos, versiones o la respuesta a una pregunta de Claude.
---

# Calculator

El usuario quiere pasar números y elegir qué hacer con ellos, como en una calculadora.

## 1. Lee los números

- La coma separa números y el punto marca los decimales: `3,5` son dos números, el 3 y el 5; `3.5` es uno.
- Si la lista usa punto y coma (`3,5; 2,1`), la coma es decimal.
- Conserva el orden y los signos. El orden cambia el resultado al restar y dividir.
- Si un elemento no es un número, di cuál es y pide que lo corrija. No lo descartes en silencio, porque el resultado sería otro.

## 2. Ofrece las operaciones

Si el usuario ya indicó la operación, pasa directamente al cálculo. Si no, muestra este menú y espera su respuesta, sin adelantar resultados:

```markdown
🧮 **Números:** 10, 5, 2

1. ➕ Sumar
2. ➖ Restar
3. ✖️ Multiplicar
4. ➗ Dividir
5. 📊 Promedio

¿Qué operación hago? Responde con el número o el nombre.
```

Escribe el menú como texto. La herramienta AskUserQuestion admite cuatro opciones como máximo y aquí hay cinco.

Acepta el número de la opción, el nombre, el símbolo, varias operaciones a la vez ("1 y 5") o "todas". Mientras el menú esté pendiente, un número del 1 al 5 es una opción, y una lista nueva de números reemplaza a la anterior.

## 3. Calcula

| Operación | Cómo se hace | Con 10, 5, 2 |
| --- | --- | --- |
| Sumar | Suma todos | 17 |
| Restar | De izquierda a derecha, desde el primero | 10 − 5 − 2 = 3 |
| Multiplicar | Multiplica todos | 100 |
| Dividir | De izquierda a derecha, desde el primero | 10 ÷ 5 ÷ 2 = 1 |
| Promedio | Suma dividida entre la cantidad de números | 17 ÷ 3 ≈ 5.6667 |

Haz mentalmente solo las cuentas sencillas con pocos enteros pequeños. Para lo demás usa PowerShell, porque es fácil equivocarse con decimales, listas largas o cifras grandes. El sufijo `d` da precisión decimal exacta:

```powershell
(12.75d * 3.4d * 89d).ToString([cultureinfo]::InvariantCulture)
```

Si el resultado es demasiado grande para `d`, usa `[bigint]` con los enteros entre comillas, para que PowerShell no los redondee: `([bigint]"123" * [bigint]"456").ToString()`.

Al dividir, si algún número después del primero es 0, explica que no se puede dividir entre cero y ofrece las otras operaciones.

## 4. Muestra el resultado

```markdown
**Suma:** 10 + 5 + 2 = **17**

¿Otra operación con estos números, o me pasas otros?
```

Usa punto para los decimales, igual que en la entrada. Redondea a 4 decimales como máximo y escribe `≈` cuando hayas redondeado. Si la lista es larga, abrevia la operación e indica cuántos números son.
