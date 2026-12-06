# Implementación de grafos en Java

Este proyecto implementa un grafo genérico: sus vértices pueden ser, por ejemplo, textos, números u objetos. Permite crear grafos dirigidos o no dirigidos, con o sin pesos, y trabajar con sus vértices, aristas y recorridos.

## Requisitos

- Java 23
- Maven

## Crear un grafo

El constructor permite escoger si el grafo será dirigido y si sus aristas tendrán pesos. Un grafo dirigido permite recorrer una arista en el sentido indicado; uno no dirigido conecta sus vértices en ambos sentidos.

```java
import java.util.List;

import com.mycompany.grafo_261147.Grafo;
import com.mycompany.grafo_261147.TipoGrafo;

Grafo<String> grafo = new Grafo<>(TipoGrafo.DIRIGIDO_PONDERADO);
```

También se puede usar el constructor con dos opciones:

```java
Grafo<String> dirigidoPonderado = new Grafo<>(true, true);
Grafo<String> noDirigidoSinPesos = new Grafo<>(false, false);
```
El primer valor representa si será dirigido o no, true para dirigido, false para no dirigido.
El segundo valor representa si será ponderado o no, true para ponderado, false para no ponderado.
Si se usa `new Grafo<>()` sin opciones, se crea un grafo no dirigido y no ponderado.

## Agregar y quitar vértices

`insertarVertice` agrega un vértice. Devuelve `true` si lo agregó y `false` si ya estaba en el grafo. `eliminarVertice` quita el vértice y también las aristas que lo conectaban.

```java
grafo.insertarVertice("A");
grafo.insertarVertice("B");
grafo.insertarVertice("C");

grafo.eliminarVertice("C");
```

Los vértices deben ser distintos de `null`. El método `obtenerVertices()` permite consultarlos en orden de inserción; no modifiques directamente la lista que devuelve.

## Agregar y quitar aristas

En un grafo ponderado se puede indicar el peso de cada arista. En un grafo sin pesos, o cuando se usa la versión sin peso, la arista se crea con peso `1`.

```java
grafo.insertarArista("A", "B", 2.0); // arista con peso 2
grafo.insertarArista("B", "C", 1.0); // arista con peso 1

grafo.eliminarArista("B", "C");
```

Los dos vértices deben existir antes de agregar una arista. En un grafo dirigido, `A` a `B` no significa que exista también una arista de `B` a `A`. En uno no dirigido, agregar o quitar una arista afecta a ambos sentidos. Si se agrega de nuevo una arista que ya existía, se actualiza su peso.

## Consultar e imprimir el grafo

Estos métodos imprimen información en la consola:

```java
grafo.imprimirMatrizAdyacencia(); // tabla que muestra las conexiones y sus pesos
grafo.imprimirAdyacentes("A");    // vértices conectados desde A
grafo.imprimirVertices();         // todos los vértices, en orden de inserción
```

En la matriz, `0` representa que no hay conexión y `1` representa una arista sin peso. En un grafo ponderado, se muestra el peso de cada arista. Para consultar estos datos sin imprimirlos, también están disponibles `getAdyacentesDe("A")` y `obtenerVertices()`.

## Recorridos y algoritmos

Los ejemplos de esta sección usan el siguiente grafo dirigido y ponderado:

```java
Grafo<String> grafo = new Grafo<>(TipoGrafo.DIRIGIDO_PONDERADO);

grafo.insertarVertice("A");
grafo.insertarVertice("B");
grafo.insertarVertice("C");
grafo.insertarVertice("D");

grafo.insertarArista("A", "B", 2.0);
grafo.insertarArista("A", "C", 5.0);
grafo.insertarArista("B", "C", 1.0);
grafo.insertarArista("B", "D", 4.0);
grafo.insertarArista("C", "D", 2.0);
```

### BFS (búsqueda en anchura)

Se ejecuta con `BusquedaEnAnchura`:

```java
grafo.BusquedaEnAnchura("A");
```

BFS explora primero los vecinos más cercanos al punto de inicio (en este caso "A") y luego continúa con los que están más lejos. Es útil para encontrar cuántos pasos separan dos vértices, revisar qué partes del grafo se pueden alcanzar o explorar conexiones por niveles.

### DFS (búsqueda en profundidad)

Se ejecuta con `BusquedaEnProfundidad`:

```java
grafo.BusquedaEnProfundidad();
```

DFS sigue un camino todo lo posible antes de volver atrás y probar otro. Es útil para recorrer el grafo, descubrir si hay conexiones entre sus partes y explorar caminos. Esta implementación empieza desde el primer vértice insertado y después recorre también los vértices que hayan quedado desconectados.

### Dijkstra

Se ejecuta con `dijkstra`, que devuelve un `ResultadoCaminos<String>` con **dos listas**: las distancias mínimas y los predecesores de cada camino:

```java
ResultadoCaminos<String> resultado = grafo.dijkstra("A");
List<Double> distancias = resultado.getDistancias();
List<String> predecesores = resultado.getPredecesores();
List<String> vertices = grafo.obtenerVertices();

for (int i = 0; i < distancias.size(); i++) {
    String distancia = distancias.get(i) == Double.MAX_VALUE
            ? "inalcanzable"
            : distancias.get(i).toString();
    System.out.println(vertices.get(i) + ": " + distancia
            + ", predecesor: " + predecesores.get(i));
}
```

`getDistancias()` y `getPredecesores()` siguen el mismo orden que `obtenerVertices()`, por lo que la posición `i` corresponde al mismo vértice en ambas. Es útil para encontrar la ruta de menor costo, por ejemplo, la ruta más corta entre lugares o la alternativa más económica entre opciones conectadas. En esta implementación se usa con grafos dirigidos y los pesos de las aristas deben ser cero o positivos. Un vértice al que no se llega conserva el valor `Double.MAX_VALUE` y su predecesor es `null`.

### Ordenamiento topológico

Se ejecuta con `ordenamientoTopologico`, que devuelve una lista de vértices en la cual u va antes que v:

```java
List<String> orden = grafo.ordenamientoTopologico();
System.out.println(orden);
```

Es útil para ordenar tareas que tienen dependencias: si una tarea debe hacerse antes que otra, aparecerá primero en la lista. Solo tiene sentido para grafos dirigidos sin ciclos (DAG). Si el grafo tiene ciclos, no existe un orden que satisfaga todas las dependencias (no he puesto algoritmos para detectar ciclos) este método puede devolver una lista incompleta en ese caso.

### Caminos más cortos en un DAG

Solo funciona en grafos dirigidos y aciclicos.

`caminosMasCortosDAG` devuelve un `ResultadoCaminos<String>` con **dos listas**: las distancias mínimas y los predecesores de cada camino:

```java
ResultadoCaminos<String> resultado = grafo.caminosMasCortosDAG("A");
List<Double> distanciasDAG = resultado.getDistancias();
List<String> predecesoresDAG = resultado.getPredecesores();
List<String> vertices = grafo.obtenerVertices();

for (int i = 0; i < distanciasDAG.size(); i++) {
    String distancia = distanciasDAG.get(i) == Double.MAX_VALUE
            ? "inalcanzable"
            : distanciasDAG.get(i).toString();
    System.out.println(vertices.get(i) + ": " + distancia
            + ", predecesor: " + predecesoresDAG.get(i));
}
```

Las listas también siguen el orden de `obtenerVertices()` (no el del ordenamiento topológico). Este método sirve para buscar rutas de menor costo cuando las conexiones forman un DAG; a diferencia de Dijkstra, puede trabajar con pesos negativos, siempre que el grafo no tenga ciclos. Los vértices inalcanzables conservan `Double.MAX_VALUE` y su predecesor es `null`.

### Kruskal (árbol de expansión mínima)

`kruskal` devuelve las aristas de menor costo que conectan todos los vértices sin formar ciclos. Está pensado para grafos no dirigidos y ponderados; el resultado se devuelve ordenado de menor a mayor peso:

```java
import java.util.List;

import com.mycompany.grafo_261147.Arista;
import com.mycompany.grafo_261147.Grafo;

Grafo<String> grafoNoDirigido = new Grafo<>(false, true);
grafoNoDirigido.insertarVertice("A");
grafoNoDirigido.insertarVertice("B");
grafoNoDirigido.insertarVertice("C");
grafoNoDirigido.insertarVertice("D");

grafoNoDirigido.insertarArista("A", "B", 2.0);
grafoNoDirigido.insertarArista("A", "C", 5.0);
grafoNoDirigido.insertarArista("B", "C", 1.0);
grafoNoDirigido.insertarArista("B", "D", 4.0);
grafoNoDirigido.insertarArista("C", "D", 2.0);

List<Arista<String>> aristasMST = grafoNoDirigido.kruskal();
for (Arista<String> arista : aristasMST) {
    System.out.println(arista);
}
```

El algoritmo ordena las aristas por peso y las agrega solo si conectan componentes que todavía no estaban conectados, evitando así ciclos. Si el grafo es conexo, devuelve un árbol de expansión mínima con `V - 1` aristas; si no es conexo, devuelve un bosque de expansión mínima. Es útil, por ejemplo, para conectar ciudades al menor costo total según las distancias asignadas a las rutas.

## Visualización del mapa de Sonora

Con este grafo fue posible implementar la visualización de un Mapa de Sonora en Java

- `DatosSonora`: grafo no dirigido y ponderado (distancias en km) y coordenadas de cada ciudad sobre el mapa.
- `PanelMapaSonora`: dibuja la imagen del mapa de fondo como fondo y traza encima los vértices y aristas leyendo el grafo. Un clic resalta la ciudad o la arista más cercana; solo puede haber un elemento resaltado y un clic en zona vacía lo quita. También dibuja sobre cada ciudad el nivel de BFS o el orden de descubrimiento de DFS, en el color de resaltado.
- `VisualizadorMapaSonora`: `JFrame` con el panel y una barra de estado que muestra la selección.

Para abrirlo, ejecuta la clase `VisualizadorMapaSonora` (método `main`). Maven copia la imagen al classpath mediante la sección `<resources>` de `pom.xml`.

## Errores y excepciones

Los métodos no declaran `throws Exception`: utilizan excepciones específicas y no verificadas:

- `NullPointerException`: se pasó `null` donde se esperaba un vértice o un tipo de grafo.
- `IllegalArgumentException`: el vértice no existe, los vértices son iguales al actualizar un peso o el peso no es un número.
- `UnsupportedOperationException`: la operación no es válida para el tipo de grafo (por ejemplo, pesos en un grafo no ponderado o Dijkstra en uno no dirigido).
- `IllegalStateException`: se intenta recorrer un grafo sin vértices.

Todos los métodos públicos y privados están documentados con Javadoc.

## Pendientes

- Detección de ciclos en grafos dirigidos