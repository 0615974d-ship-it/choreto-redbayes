# choredesianas57

## Descripción del proyecto

Aplicación Android desarrollada en Java con Android Studio para construir, visualizar y resolver redes bayesianas mediante el método de eliminación de variables.

Proyecto académico de la asignatura Modelos Probabilistas.

## Objetivo

Desarrollar una aplicación que permita representar redes bayesianas, definir sus variables, establecer relaciones de dependencia, registrar tablas de probabilidad condicional y realizar consultas probabilísticas.

## Tecnologías utilizadas

- Java.
- Android Studio.
- XML.
- Gradle.
- JUnit 4.
- Git.
- GitHub.

## Estado del proyecto

Proyecto en desarrollo.

Actualmente se encuentra implementada la estructura
de la red bayesiana, la administración de tablas de
probabilidad condicional (CPT), las operaciones
matemáticas sobre factores probabilísticos y el motor
de inferencia mediante eliminación de variables.

El motor permite realizar consultas probabilísticas
con y sin evidencia, incluyendo múltiples variables
observadas.

La implementación cuenta con 84 pruebas unitarias
ejecutadas exitosamente mediante JUnit 4.

Se han comprobado redes bayesianas de 3, 4, 5, 6 y
10 nodos a nivel del motor de inferencia.

La siguiente etapa corresponde al desarrollo de
la interfaz gráfica de la aplicación Android.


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
- Consultas sobre variables observadas.
- Detección de evidencias de probabilidad cero.
- Soporte de variables con múltiples estados.
- Generación de distribuciones de probabilidad.
- Conservación de la estructura y CPT originales.


### MainActivity.java

Clase correspondiente a la actividad principal de la aplicación Android.

La interfaz gráfica para construir y consultar redes bayesianas se encuentra pendiente de desarrollo.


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
| InferenciaConjuntaTest| 3 | 0 |
| Total | 87 | 0 |


### Último resultado verificado

- Pruebas ejecutadas: 84.
- Pruebas exitosas: 84.
- Pruebas fallidas: 0.
- Pruebas omitidas: 0.
- Porcentaje de éxito: 100%.
- Duración reportada: 0.873 segundos.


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


### Pruebas del motor de inferencia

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

### Validación de redes bayesianas

| Cantidad de nodos | Resultado |
|---:|---|
| 3 | Exitoso |
| 4 | Exitoso |
| 5 | Exitoso |
| 6 | Exitoso |
| 10 | Exitoso |

Las validaciones se realizaron mediante pruebas
unitarias del motor de inferencia.

La validación desde la interfaz gráfica permanece
pendiente de desarrollo.


## Ejecución de pruebas

Desde la terminal de Linux, ubicada en la raíz del proyecto:

```bash
./gradlew :app:testDebugUnitTest
```

Para consultar el reporte HTML:

```bash
xdg-open app/build/reports/tests/testDebugUnitTest/index.html
```

## Instalación y ejecución

1. Clonar el repositorio.
2. Abrir el proyecto en Android Studio.
3. Sincronizar las dependencias de Gradle.
4. Seleccionar un dispositivo Android o emulador.
5. Ejecutar la aplicación.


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
- [ ] Interfaz gráfica de construcción de redes.
- [ ] Visualización gráfica de nodos y arcos.
- [ ] Importación y exportación de redes.
- [ ] Pruebas con redes de 3, 4, 5, 6 y 10 nodos.
- [ ] Manual de usuario.
- [ ] Validación final de la aplicación.
