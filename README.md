
# choredesianas57

## Descripción del proyecto

Aplicación Android desarrollada en Java con Android Studio para
construir, visualizar y resolver redes bayesianas mediante el
método de eliminación de variables.

Proyecto académico de la asignatura Modelos Probabilistas.

## Objetivo

Desarrollar una aplicación que permita representar redes
bayesianas de 3 a 10 nodos, definir sus variables, establecer
relaciones de dependencia, registrar tablas de probabilidad
condicional y realizar consultas probabilísticas individuales
y conjuntas, con o sin evidencia.

La aplicación permite guardar y recuperar redes completas
mediante archivos JSON utilizando una interfaz gráfica Android.

## Tecnologías utilizadas

- Java.
- Android Studio.
- XML.
- Gradle.
- JUnit 4.
- org.json.
- Android Canvas.
- Storage Access Framework (SAF).
- Git.
- GitHub.


## Estado del proyecto

Proyecto en desarrollo, actualmente en etapa de pruebas
integrales y preparación de documentación final.

Se encuentran implementados:

- Modelo de nodos bayesianos.
- Administración de redes bayesianas.
- Grafos dirigidos acíclicos (DAG).
- Tablas de probabilidad condicional (CPT).
- Operaciones sobre factores probabilísticos.
- Algoritmo de eliminación de variables.
- Motor de inferencia probabilística.
- Interfaz gráfica Android.
- Visualización de nodos y arcos.
- Editor gráfico de tablas CPT.
- Consultas individuales y conjuntas.
- Selección dinámica de evidencias.
- Presentación de distribuciones de probabilidad.
- Importación y exportación de redes mediante JSON.
- Validación de archivos importados.
- Manejo de errores mediante mensajes en pantalla.

La implementación cuenta con 98 pruebas unitarias
ejecutadas exitosamente mediante JUnit 4.

Se han comprobado redes bayesianas de 3, 4, 5, 6 y
10 nodos a nivel del motor de inferencia individual.

También se ha comprobado el funcionamiento de la interfaz
gráfica utilizando una red de tres nodos en un dispositivo
Android, incluyendo su exportación, importación y posterior
consulta probabilística.

La siguiente etapa corresponde a las pruebas integrales,
las mejoras de presentación de resultados y la documentación
final del proyecto.


## Arquitectura del proyecto

### NodoBayesiano.java

Clase encargada de representar una variable de la red bayesiana.

Funcionalidades:

- Almacenamiento del nombre del nodo.
- Registro de estados.
- Validación de estados.
- Consulta de nombre y estados.
- Protección de la lista de estados mediante copias defensivas.


### RedBayesiana.java

Clase encargada de administrar la estructura de la red bayesiana.

Funcionalidades:

- Registro de nodos.
- Validación de nodos duplicados.
- Capacidad máxima de 10 nodos.
- Creación de arcos dirigidos.
- Validación de arcos duplicados.
- Consulta de nodos padres.
- Detección de ciclos mediante búsqueda en profundidad (DFS).
- Construcción de grafos dirigidos acíclicos (DAG).
- Creación y almacenamiento de tablas CPT.
- Validación de compatibilidad estructural de las CPT.
- Validación global de las tablas de probabilidad.


### TablaCPT.java

Clase encargada de administrar las tablas de probabilidad condicional.

Funcionalidades:

- Asociación de una tabla con un nodo y sus padres.
- Cálculo de filas y columnas.
- Cálculo de la cantidad de probabilidades.
- Almacenamiento de probabilidades mediante LinkedHashMap.
- Validación de estados de los padres.
- Validación de probabilidades entre 0 y 1.
- Rechazo de valores NaN e infinitos.
- Validación de la suma de probabilidades.
- Consulta de filas completas.
- Consulta de probabilidades individuales.
- Protección de datos mediante copias defensivas.
- Detección de tablas incompletas.
- Detección de cambios en los estados originales.


### Factor.java

Clase encargada de representar y administrar factores
probabilísticos utilizados en el algoritmo de
eliminación de variables.

Funcionalidades:

- Administración de variables y sus estados.
- Validación de variables y estados.
- Almacenamiento y consulta de valores numéricos.
- Cálculo de combinaciones posibles.
- Verificación de factores completos.
- Protección mediante copias defensivas.
- Conversión de tablas CPT a factores.
- Generación recursiva de combinaciones.
- Reducción mediante evidencia.
- Multiplicación de factores probabilísticos.
- Marginalización de variables.
- Normalización de factores.
- Manejo de factores escalares.
- Validación de operaciones inválidas.
- Detección de desbordamiento durante la normalización.


### MotorInferencia.java

Clase encargada de realizar consultas probabilísticas
mediante el algoritmo de eliminación de variables.

Funcionalidades:

- Validación de redes y consultas probabilísticas.
- Validación de variables y estados de evidencia.
- Verificación de tablas CPT completas.
- Conversión automática de CPT a factores.
- Reducción de factores mediante evidencia.
- Multiplicación de factores relacionados.
- Eliminación de variables ocultas.
- Normalización de resultados.
- Consultas sin evidencia.
- Consultas con múltiples evidencias.
- Consultas individuales.
- Consultas conjuntas.
- Consultas conjuntas condicionadas por evidencia.
- Consultas sobre variables observadas mediante el método individual.
- Detección de evidencias de probabilidad cero.
- Soporte de variables con múltiples estados.
- Generación de distribuciones de probabilidad.
- Conservación de la estructura y CPT originales.

El método consultarConjunta() permite seleccionar múltiples
variables objetivo y calcular su distribución conjunta.

La interfaz gráfica evita seleccionar simultáneamente un
nodo como variable objetivo y como evidencia.


### MainActivity.java

Clase correspondiente a la actividad principal de la
aplicación Android.

Funcionalidades:

- Registro de nodos mediante formularios gráficos.
- Registro de estados separados por comas.
- Validación de datos ingresados por el usuario.
- Actualización del contador de nodos.
- Presentación de la lista de nodos.
- Selección de nodos padres e hijos.
- Registro de relaciones dirigidas.
- Actualización de la lista de arcos.
- Integración con la visualización gráfica.
- Configuración de tablas CPT.
- Contador de tablas CPT completas.
- Generación dinámica de CheckBox para consultas.
- Selección de múltiples variables objetivo.
- Generación dinámica de Spinner para evidencias.
- Exclusión automática de variables objetivo como evidencia.
- Conexión con el motor de inferencia.
- Presentación de resultados probabilísticos.
- Presentación de la suma de probabilidades.
- Exportación de redes mediante archivos JSON.
- Importación de redes mediante archivos JSON.
- Integración con el selector de documentos de Android.
- Confirmación antes de reemplazar una red existente.
- Actualización de la interfaz después de importar una red.
- Manejo de excepciones mediante mensajes y Toast.


### VistaRedBayesiana.java

Clase personalizada encargada de representar gráficamente
la estructura de la red bayesiana mediante Android Canvas.

Funcionalidades:

- Representación visual de nodos.
- Distribución circular de los nodos.
- Dibujo de relaciones dirigidas.
- Representación de arcos mediante flechas.
- Presentación de nombres de nodos.
- Actualización gráfica al modificar la red.
- Visualización del estado de una red vacía.


### EditorCPT.java

Clase encargada de proporcionar una interfaz gráfica
para configurar tablas de probabilidad condicional.

Funcionalidades:

- Recuperación de tablas CPT existentes.
- Creación de tablas CPT cuando sea necesario.
- Cálculo de combinaciones de estados de los padres.
- Generación dinámica de campos de probabilidades.
- Navegación entre filas de la tabla CPT.
- Recuperación de probabilidades guardadas.
- Registro de probabilidades por fila.
- Validación de campos vacíos.
- Validación de valores numéricos.
- Validación de probabilidades mediante TablaCPT.
- Presentación del progreso de configuración.
- Actualización del contador de CPT completas.
- Manejo de errores mediante mensajes al usuario.


### GestorJSON.java

Clase encargada de serializar y reconstruir redes bayesianas
mediante documentos JSON.

Funcionalidades:

- Exportación de redes mediante JSON.
- Importación de redes mediante JSON.
- Identificación del formato choredesianas57-1.
- Conservación de nombres de nodos.
- Conservación de estados.
- Conservación del orden de los padres.
- Conservación de arcos dirigidos.
- Conservación de las tablas CPT.
- Validación de la cantidad de nodos.
- Validación de archivos vacíos.
- Validación del formato de archivo.
- Detección de elementos duplicados.
- Detección de filas CPT duplicadas.
- Rechazo de probabilidades no numéricas.
- Rechazo de probabilidades fuera de rango.
- Rechazo de tablas CPT incompletas.
- Detección de ciclos durante la reconstrucción.
- Reconstrucción independiente de la red importada.

El método exportar() transforma una RedBayesiana en
un documento JSON.

El método importar() reconstruye una nueva instancia
de RedBayesiana y valida su contenido antes de devolverla.

La reconstrucción independiente evita modificar la red
actual cuando se importa un archivo inválido.


### activity_main.xml

Archivo encargado de definir la estructura visual de
la actividad principal de Android.

Componentes:

- Formularios de registro de nodos.
- Contador y lista de nodos.
- Selectores de relaciones dirigidas.
- Botones de registro.
- Lista de arcos.
- Vista personalizada de la red bayesiana.
- Sección de configuración de tablas CPT.
- Contenedor dinámico de variables de consulta.
- Contenedor dinámico de evidencias.
- Botón de cálculo de probabilidades.
- Sección de resultados probabilísticos.
- Sección de administración de archivos.
- Botón para guardar redes JSON.
- Botón para abrir redes JSON.
- Desplazamiento vertical mediante ScrollView.


## Algoritmo de eliminación de variables

El procedimiento implementado comprende las siguientes etapas:

1. Validación de la red bayesiana.
2. Validación de las tablas CPT.
3. Identificación de variables objetivo.
4. Identificación de variables observadas.
5. Conversión de las tablas CPT a factores.
6. Reducción de factores mediante evidencia.
7. Identificación de variables ocultas.
8. Multiplicación de factores relacionados.
9. Marginalización de variables ocultas.
10. Multiplicación de los factores restantes.
11. Normalización de la distribución resultante.
12. Presentación de las probabilidades.

El algoritmo permite resolver consultas sin construir
necesariamente la distribución conjunta completa de
todas las variables de la red.


## Importación y exportación de redes

La aplicación utiliza el selector de documentos nativo
de Android mediante Storage Access Framework.

El usuario puede guardar y recuperar redes bayesianas
sin solicitar permisos generales de almacenamiento.

Los archivos utilizan codificación UTF-8 y contienen:

- Identificador del formato.
- Nombres de nodos.
- Estados de cada nodo.
- Nodos padres.
- Combinaciones de estados de los padres.
- Probabilidades de cada fila CPT.

### Formato JSON

El identificador de la versión del formato es:

choredesianas57-1

Ejemplo ilustrativo de la representación de un nodo raíz:

```json
{
    "formato": "choredesianas57-1",
    "nodos": [
        {
            "nombre": "Lluvia",
            "estados": ["Si", "No"],
            "padres": [],
            "cpt": [
                {
                    "estadosPadres": [],
                    "probabilidades": [0.3, 0.7]
                }
            ]
        }
    ]
}
```

El ejemplo anterior muestra la estructura de un solo nodo.
Un archivo válido debe contener entre 3 y 10 nodos y todas
sus tablas CPT completas.

### Proceso de exportación

1. Validar la red.
2. Comprobar que todas las CPT estén completas.
3. Convertir la red en texto JSON.
4. Abrir el selector de documentos de Android.
5. Seleccionar la ubicación y el nombre del archivo.
6. Guardar el documento utilizando UTF-8.
7. Informar al usuario del resultado de la operación.

### Proceso de importación

1. Seleccionar un archivo.
2. Leer su contenido.
3. Validar el identificador del formato.
4. Reconstruir los nodos y sus estados.
5. Reconstruir los arcos dirigidos.
6. Reconstruir las tablas CPT.
7. Validar la red recuperada.
8. Solicitar confirmación si existe una red abierta.
9. Reemplazar la red actual.
10. Actualizar todos los componentes gráficos.

Si el archivo es inválido, la red actual se conserva.

El almacenamiento se realiza mediante guardado manual.
Actualmente no se dispone de guardado automático.


## Pruebas unitarias

Las pruebas unitarias se realizan mediante JUnit 4.

| Clase de prueba | Pruebas | Fallos |
|---|---:|---:|
| ExampleUnitTest | 1 | 0 |
| NodoBayesianoTest | 3 | 0 |
| RedBayesianaTest | 13 | 0 |
| TablaCPTTest | 10 | 0 |
| IntegracionCPTTest | 5 | 0 |
| FactorTest | 30 | 0 |
| MotorInferenciaTest | 22 | 0 |
| InferenciaConjuntaTest | 3 | 0 |
| GestorJSONTest | 11 | 0 |
| Total | 98 | 0 |


### Último resultado verificado mediante informe HTML

- Fecha: 9 de diciembre de 2026.
- Hora: 14:48:51.
- Pruebas ejecutadas: 98.
- Pruebas exitosas: 98.
- Pruebas fallidas: 0.
- Pruebas omitidas: 0.
- Porcentaje de éxito: 100%.
- Duración reportada: 2.166 segundos.
- Versión de Gradle reportada: 9.6.0.

Estos resultados corresponden a pruebas unitarias locales
ejecutadas en la JVM. Las pruebas funcionales de la interfaz
gráfica se documentan de manera independiente.


### Evolución de las pruebas unitarias

| Unidad | Pruebas acumuladas | Fallos |
|---|---:|---:|
| Unidad 5 - Nodos y redes | 17 | 0 |
| Unidad 6 - Tablas CPT | 32 | 0 |
| Unidad 7 - Factores | 62 | 0 |
| Unidad 8 - Motor de inferencia | 84 | 0 |
| Unidad 9 - Inferencia conjunta | 87 | 0 |
| Unidad 10 - Importación y exportación JSON | 98 | 0 |


### Pruebas de factores probabilísticos

| Categoría | Pruebas | Fallos |
|---|---:|---:|
| Constructor y validaciones | 6 | 0 |
| Almacenamiento y consultas | 7 | 0 |
| Conversión de CPT a factores | 3 | 0 |
| Reducción mediante evidencia | 3 | 0 |
| Multiplicación de factores | 5 | 0 |
| Marginalización | 3 | 0 |
| Normalización | 3 | 0 |
| Total | 30 | 0 |

Las pruebas comprueban operaciones válidas,
manejo de excepciones, protección de datos,
factores escalares y validaciones numéricas.


### Pruebas del motor de inferencia individual

| Categoría | Pruebas | Fallos |
|---|---:|---:|
| Validaciones y excepciones | 6 | 0 |
| Consultas probabilísticas | 6 | 0 |
| Evidencias imposibles | 2 | 0 |
| Estructuras especiales | 2 | 0 |
| Redes de diferentes tamaños | 4 | 0 |
| Variables con más de dos estados | 1 | 0 |
| Consultas consecutivas | 1 | 0 |
| Total | 22 | 0 |

Las pruebas verifican los resultados del algoritmo
de eliminación de variables mediante valores
calculados matemáticamente.


### Pruebas del motor de inferencia conjunta

| Prueba | Resultado |
|---|---|
| Consulta conjunta sin evidencia | Exitoso |
| Consulta conjunta con evidencia | Exitoso |
| Distribución conjunta completa | Exitoso |
| Total | 3 pruebas exitosas |

Las pruebas comprueban las probabilidades de las
combinaciones de estados de múltiples variables
objetivo y la normalización de los resultados.


### Pruebas de importación y exportación JSON

| Prueba | Resultado |
|---|---|
| Exportación e importación completa | Exitoso |
| Conservación de resultados de inferencia | Exitoso |
| Formato incorrecto | Exitoso |
| JSON mal formado | Exitoso |
| Cantidad incorrecta de nodos | Exitoso |
| Filas CPT duplicadas | Exitoso |
| CPT incompletas | Exitoso |
| Probabilidades no numéricas | Exitoso |
| Suma de probabilidades incorrecta | Exitoso |
| Importación de redes con ciclos | Exitoso |
| Exportación de redes incompletas | Exitoso |
| Total | 11 pruebas exitosas |

Las pruebas de JSON se ejecutan utilizando la dependencia:

```kotlin
testImplementation("org.json:json:20240303")
```

Esta dependencia se utiliza exclusivamente para las pruebas
unitarias locales.


## Pruebas funcionales en Android

La aplicación se ha ejecutado en un dispositivo Android
para comprobar el funcionamiento de la interfaz gráfica,
el motor de inferencia y la administración de archivos.

### Pruebas funcionales de consultas probabilísticas

| Prueba | Resultado |
|---|---|
| Consulta individual sin evidencia | Exitosa |
| Consulta individual con evidencia | Exitosa |
| Consulta con múltiples evidencias | Exitosa |
| Inferencia inversa | Exitosa |
| Consulta conjunta sin evidencia | Exitosa |
| Consulta conjunta con evidencia | Pendiente |
| Rechazo de consulta vacía | Exitosa |
| Consulta conjunta de tres nodos | Exitosa |
| Exclusión automática de evidencias | Exitosa |
| Rechazo de CPT incompletas | Pendiente |
| Validación del mínimo de nodos | Pendiente |
| Rechazo de evidencia imposible | Pendiente |

Resumen:

- Pruebas planificadas: 12.
- Pruebas exitosas verificadas: 8.
- Pruebas pendientes: 4.


### Pruebas funcionales de importación y exportación

| Prueba | Resultado |
|---|---|
| Guardado de archivo JSON | Exitosa |
| Recuperación de nodos, arcos y CPT | Exitosa |
| Inferencia después de importar | Exitosa |
| Rechazo de un archivo inválido | Exitosa |
| Cancelación del reemplazo de la red | Pendiente |

Resumen:

- Pruebas planificadas: 5.
- Pruebas exitosas verificadas: 4.
- Pruebas pendientes: 1.

Se comprobó el almacenamiento del archivo de una red
de tres nodos en la carpeta Descargas del dispositivo.

Después de importar la red se recuperaron sus nodos,
arcos y tablas CPT, obteniendo nuevamente los resultados
probabilísticos esperados.

También se comprobó el rechazo de un archivo GIF
seleccionado como documento de importación.

Posteriormente se mejoró el mensaje de error mostrado
al usuario cuando se selecciona un archivo JSON inválido.
La compilación posterior fue exitosa; queda pendiente
comprobar visualmente el mensaje actualizado.


### Resumen general de pruebas funcionales

| Categoría | Planificadas | Exitosas | Pendientes |
|---|---:|---:|---:|
| Consultas probabilísticas | 12 | 8 | 4 |
| Importación y exportación | 5 | 4 | 1 |
| Total | 17 | 12 | 5 |

Las pruebas pendientes se realizarán durante la
etapa de validación integral de la aplicación.

Las pruebas funcionales verificadas cuentan con
capturas de pantalla revisadas de la aplicación.


## Ejemplo de red bayesiana

Para comprobar el funcionamiento de la aplicación
se utilizó una red bayesiana de tres nodos.

### Variables

- Lluvia.
- Mucho.
- Mojado.

Cada variable contiene dos estados: Si y No.

### Estructura de la red

```mermaid
graph TD
    A[Lluvia] --> C[Mojado]
    B[Mucho] --> C
```

### Tablas CPT de los nodos raíz

| Nodo | Si | No |
|---|---:|---:|
| Lluvia | 0.30 | 0.70 |
| Mucho | 0.40 | 0.60 |

### Tabla CPT de Mojado

| Lluvia | Mucho | Mojado = Si | Mojado = No |
|---|---|---:|---:|
| Si | Si | 0.95 | 0.05 |
| Si | No | 0.80 | 0.20 |
| No | Si | 0.60 | 0.40 |
| No | No | 0.10 | 0.90 |

### Resultados verificados en Android

| Consulta | Probabilidad |
|---|---:|
| P(Mojado = Si) | 0.468000 |
| P(Mojado = No) | 0.532000 |
| P(Mojado = Si dado Lluvia = Si) | 0.860000 |
| P(Mojado = Si dado Lluvia = Si, Mucho = Si) | 0.950000 |
| P(Lluvia = Si dado Mojado = Si) | 0.551282 |
| P(Lluvia = Si, Mucho = Si) | 0.120000 |

### Distribución conjunta completa

| Lluvia | Mucho | Mojado | Probabilidad |
|---|---|---|---:|
| Si | Si | Si | 0.114000 |
| Si | Si | No | 0.006000 |
| Si | No | Si | 0.144000 |
| Si | No | No | 0.036000 |
| No | Si | Si | 0.168000 |
| No | Si | No | 0.112000 |
| No | No | Si | 0.042000 |
| No | No | No | 0.378000 |
| | | Total | 1.000000 |

Los resultados obtenidos mediante la interfaz gráfica
coinciden con los valores calculados matemáticamente.


### Resultados después de importar la red

| Probabilidad | Esperada | Obtenida |
|---|---:|---:|
| P(Mojado = Si) | 0.468000 | 0.468000 |
| P(Mojado = No) | 0.532000 | 0.532000 |
| Suma de probabilidades | 1.000000 | 1.000000 |

La exportación e importación conservaron los datos
necesarios para reproducir correctamente esta consulta.


## Validación de redes bayesianas

| Cantidad de nodos | Motor de inferencia individual | Interfaz gráfica |
|---:|---|---|
| 3 | Exitoso | Parcialmente verificado |
| 4 | Exitoso | Pendiente |
| 5 | Exitoso | Pendiente |
| 6 | Exitoso | Pendiente |
| 10 | Exitoso | Pendiente |

Las validaciones del motor de inferencia se realizaron
mediante pruebas unitarias.

La comprobación integral de todos los tamaños de red
mediante la interfaz gráfica permanece pendiente.


## Ejecución de pruebas

Desde la terminal de Linux, ubicada en la raíz del proyecto:

```bash
./gradlew :app:testDebugUnitTest
```

Para compilar la aplicación y ejecutar las pruebas:

```bash
./gradlew :app:assembleDebug :app:testDebugUnitTest
```

Para consultar el reporte HTML:

```bash
xdg-open app/build/reports/tests/testDebugUnitTest/index.html
```

Para ejecutar únicamente las pruebas de JSON:

```bash
./gradlew :app:testDebugUnitTest --tests "*GestorJSONTest"
```

Para ejecutar únicamente las pruebas de inferencia conjunta:

```bash
./gradlew :app:testDebugUnitTest --tests "*InferenciaConjuntaTest"
```


## Instalación y ejecución

1. Clonar el repositorio.
2. Abrir el proyecto en Android Studio.
3. Sincronizar las dependencias de Gradle.
4. Seleccionar un dispositivo Android o emulador.
5. Ejecutar la aplicación.

Para clonar el repositorio:

```bash
git clone https://github.com/0615974d-ship-it/choreto-redbayes.git
```

Para generar el APK de depuración:

```bash
./gradlew :app:assembleDebug
```

Ubicación habitual del APK generado:

```text
app/build/outputs/apk/debug/app-debug.apk
```


## Progreso del desarrollo

- [x] Configuración del proyecto Android.
- [x] Configuración del repositorio GitHub.
- [x] Implementación de nodos bayesianos.
- [x] Administración de estados.
- [x] Implementación de arcos dirigidos.
- [x] Detección de ciclos.
- [x] Implementación de tablas CPT.
- [x] Integración de las tablas CPT con la red.
- [x] Pruebas unitarias de nodos, arcos y CPT.
- [x] Implementación de factores probabilísticos.
- [x] Conversión de CPT a factores.
- [x] Reducción mediante evidencia.
- [x] Multiplicación de factores.
- [x] Marginalización de variables.
- [x] Normalización de factores.
- [x] Manejo de factores escalares.
- [x] Pruebas unitarias de factores.
- [x] Algoritmo de eliminación de variables.
- [x] Consultas probabilísticas con evidencia.
- [x] Interfaz gráfica de construcción de redes.
- [x] Visualización gráfica de nodos y arcos.
- [x] Importación y exportación de redes.
- [ ] Pruebas integrales con redes de 3, 4, 5, 6 y 10 nodos.
- [ ] Manual de usuario.
- [ ] Validación final de la aplicación.

Objetivos originales completados: 22 de 25.

Porcentaje de cumplimiento de la lista original: 88%.


## Funcionalidades adicionales implementadas

- [x] Editor gráfico de tablas CPT.
- [x] Selección dinámica de variables objetivo.
- [x] Selección dinámica de evidencias.
- [x] Consultas individuales.
- [x] Consultas conjuntas.
- [x] Consultas conjuntas con evidencia.
- [x] Presentación de distribuciones normalizadas.
- [x] Manejo de errores desde la interfaz.
- [x] Pruebas unitarias de inferencia conjunta.
- [x] Serialización de redes mediante JSON.
- [x] Reconstrucción de redes mediante JSON.
- [x] Validación de archivos importados.
- [x] Guardado mediante el selector de documentos.
- [x] Apertura mediante el selector de documentos.
- [x] Actualización gráfica después de importar.
- [x] Pruebas unitarias de JSON.


## Trabajo pendiente

### Unidad 11 - Pruebas integrales y mejoras

- [ ] Mostrar los pasos de eliminación de variables.
- [ ] Evitar resultados desactualizados al modificar consultas.
- [ ] Invalidar resultados al cambiar evidencias o CPT.
- [ ] Completar las cuatro pruebas funcionales de consultas.
- [ ] Verificar la cancelación del reemplazo de una red.
- [ ] Verificar el mensaje actualizado de archivos inválidos.
- [ ] Completar pruebas integrales con redes de 3 nodos.
- [ ] Realizar pruebas integrales con redes de 4 nodos.
- [ ] Realizar pruebas integrales con redes de 5 nodos.
- [ ] Realizar pruebas integrales con redes de 6 nodos.
- [ ] Realizar pruebas integrales con redes de 10 nodos.
- [ ] Recopilar evidencias para la entrega académica.

### Unidad 12 - Documentación y entrega final

- [ ] Elaborar el manual de usuario.
- [ ] Elaborar la documentación técnica.
- [ ] Organizar las evidencias del proyecto.
- [ ] Preparar el archivo ZIP de entrega.
- [ ] Generar el APK final.
- [ ] Actualizar el repositorio GitHub.
- [ ] Realizar la validación final.
- [ ] Preparar la presentación y defensa del proyecto.


## Repositorio

https://github.com/0615974d-ship-it/choreto-redbayes

Proyecto académico desarrollado para la asignatura
Modelos Probabilistas.
