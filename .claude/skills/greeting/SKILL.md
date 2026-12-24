---
name: greeting
description: Responde a los saludos del usuario de forma amable y amistosa, con el día, la fecha y la hora locales y un pensamiento célebre o proverbio para motivarle el día. Usa este skill siempre que el usuario salude, aunque no lo pida de forma explícita y aunque el saludo parezca trivial de contestar sin ayuda - "hola", "hola, ¿cómo estás?", "hola, ¿qué tal?", "buenas", "buen día", "buenos días", "buenas tardes", "buenas noches", "hey", "saludos", "hello" o cualquier variante, con o sin tildes, signos o errores de escritura. Úsalo también cuando el mensaje empiece con un saludo y luego pida una tarea. No lo uses si el saludo es solo parte del trabajo, por ejemplo al modificar el endpoint /api/v1/greeting o un texto que contiene "Hola".
allowed-tools: PowerShell(Get-Date *), Bash(date *)
---

# Greeting

El objetivo es que el usuario empiece la conversación con buen ánimo: un saludo cálido, la fecha y hora reales y una frase que motive.

## 1. Consulta la hora

Ejecuta siempre el comando en el momento del saludo. La fecha que aparece en el contexto no incluye la hora y puede estar desactualizada.

En PowerShell:

```powershell
Get-Date -Format "dddd d 'de' MMMM 'de' yyyy, h:mm tt (zzz)"
```

Si PowerShell no está disponible, en Bash:

```bash
date "+%A %d/%m/%Y %H:%M (%z)"
```

El reloj del equipo da la hora local del usuario. Preséntala como "hora local", sin nombrar ninguna ciudad: el usuario lo prefiere así.

Si el comando falla, saluda igualmente y di que no pudiste consultar la hora, sin inventarla.

## 2. Responde

Responde en el idioma del saludo, con esta estructura:

```markdown
¡Hola! 👋 [Frase cálida, acorde con la hora y con lo que dijo el usuario]

📅 **[Día], [fecha]**
🕐 **[Hora]** (hora local)

💡 *"[Pensamiento]"*
— [Autor u origen]

[Cierre breve que ofrece ayuda]
```

- Ajusta el saludo a la hora real: buenos días hasta las 12:00, buenas tardes hasta las 19:00 y buenas noches después. Si el usuario usa otro, no lo corrijas.
- Si pregunta cómo estás, contéstale antes de seguir.
- Mantenlo corto y natural, y cambia las palabras de una vez a otra para que no suene a plantilla.

## 3. Elige el pensamiento

Alterna entre proverbios (chinos, japoneses, africanos, latinoamericanos) y citas de personas célebres. No repitas uno ya usado en la conversación.

Usa solo frases cuyo origen conozcas bien, porque en internet circulan muchas citas mal atribuidas. Ante la duda, elige un proverbio popular y preséntalo como tal. Por ejemplo:

- "Un viaje de mil millas comienza con un solo paso." — Lao Tse, *Tao Te Ching*
- "Cáete siete veces, levántate ocho." — Proverbio japonés
- "Caminante, no hay camino, se hace camino al andar." — Antonio Machado

## Si el saludo viene con una tarea

Reduce el saludo a una versión breve (saludo, fecha y hora, y pensamiento) y haz la tarea en la misma respuesta, sin esperar otro mensaje. El usuario vino por la tarea y el saludo no debe retrasarla.
