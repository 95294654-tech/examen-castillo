package examen1;

import java.util.Scanner;
import java.net.http.*;
import java.net.URI;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class examen1 {
 static Scanner opcion;
 static String ingrese;
	public static void main(String[] args) {
	 Scanner entrada  = new Scanner(System.in);
	 List<Integer> numeros = new ArrayList<>();
		menu();
		agregarProyectos();
		modificarVotos();
		oredenarVotos();
		mostrarResultado();
		consultarIA();
	}
	
	
	private static void menu() {
		System.out.println("=========MENU=========");
		System.out.println("1-AGREGAR PROYECTO: ");
		System.out.println("2-MODIFICAR VOTOS: ");
		System.out.println("3- ORDENAR VOTOS : ");
		System.out.println("4-MOSTRAR EL PODIDO : ");
		System.out.println("5-CONSULTAR JURADO IA: ");
		System.out.println("6-SALIR");
		Scanner entrada ;
		String opcion = entrada.nextLine();
	}
	
	private static void agregarProyectos() {
     
        System.out.println("ingrese su nombre: ");
		System.out.println("ingrese los votos: ");
		Scanner entrada;
		ingrese = entrada.nextLine();
	}

	private static  void modificarVotos() {
		
		System.out.println("ingrese nombre del proyecto: ");
		System.out.println("ingrese la cantidad de votos: ");
		
		
		
	}
	
	private static void oredenarVotos(List<Integer> numeros) {
	
int aux;
	for (int i = 0; i < numeros.size() - 1; i++) {
	            for (int j = 0; j < numeros.size() - 1 - i; j++) {

	                if (numeros.get(j) > numeros.get(j + 1)) {

	                    aux = numeros.get(j);

	                    numeros.set(j, numeros.get(j + 1));
	                    numeros.set(j + 1, aux);
	                }
	            }
	        }
	    }
		
	
	
	
	private static void mostrarResultado(List<Integer> numeros) {

        for (int i = 0; i < numeros.size(); i++) {
            System.out.println("Posición " + i + ": " + numeros.get(i));
        }
		
	}
	private static void consultarIA() {

	    static String wrapTexto(String texto, int ancho) {
	        StringBuilder sb = new StringBuilder();        // donde vamos armando el texto final
	        String[] palabras = texto.split(" ");          // separa la respuesta en palabras
	        int lineaActual = 0;                           // cuántos caracteres llevamos en la línea
	        for (String palabra : palabras) {              // recorremos palabra por palabra
	            if (lineaActual + palabra.length() > ancho) {  // si la línea se pasa del ancho...
	                sb.append("\n      ");                 // ...salto de línea y sangría
	                lineaActual = 6;                       // reiniciamos el contador (la sangría ocupa 6)
	            }
	            sb.append(palabra).append(" ");            // pegamos la palabra y un espacio
	            lineaActual += palabra.length() + 1;       // sumamos lo que ocupó (palabra + espacio)
	        }
	        return sb.toString().trim();                   // devolvemos el texto ya formateado
	    }

	    // ===================== API =====================
	    // Recibe el historial de la charla y devuelve la respuesta de la IA como texto

	    static String consultarGroq(ArrayList<JSONObject> historial) throws Exception {

	        // Pasamos la lista de mensajes a un JSONArray (el formato que viaja a Groq)
	        JSONArray mensajes = new JSONArray();
	        for (JSONObject msg : historial) {
	            mensajes.put(msg);
	        }

	        // Armamos el cuerpo del pedido: qué modelo, largo máximo y la conversación entera
	        String requestBody = new JSONObject()
	            .put("model", "llama-3.3-70b-versatile")   // qué modelo de IA usamos
	            .put("max_tokens", 1000)                   // largo máximo de la respuesta
	            .put("messages", mensajes)                 // todos los mensajes de la charla
	            .toString();                               // lo convertimos a texto para enviarlo

	        HttpClient client = HttpClient.newHttpClient();            // el "cartero" que lleva el pedido
	        HttpRequest request = HttpRequest.newBuilder()
	            .uri(URI.create("https://api.groq.com/openai/v1/chat/completions"))  // a dónde lo mandamos
	            .header("Authorization", "Bearer " + System.getenv("GROQ_API_KEY"))  // la clave, leída de afuera
	            .header("Content-Type", "application/json")            // avisamos que mandamos JSON
	            .POST(HttpRequest.BodyPublishers.ofString(requestBody))// método POST con el cuerpo armado
	            .build();                                              // construimos el pedido

	        // Enviamos y esperamos la respuesta como texto
	        HttpResponse<String> response = client.send(request,
	            HttpResponse.BodyHandlers.ofString());
	        JSONObject json = new JSONObject(response.body());  // convertimos el texto de respuesta en JSON
	        // "Entramos" al JSON capa por capa hasta el texto que nos interesa
	        return json.getJSONArray("choices")   // lista de respuestas
	                   .getJSONObject(0)           // la primera
	                   .getJSONObject("message")   // su mensaje
	                   .getString("content");      // el texto final de la IA
	    }

	    // ===================== CONFIGURAR IA =====================
	    // Crea el historial y le pone la personalidad a la IA (el mensaje system)

	    static ArrayList<JSONObject> configurarIA() {
	        ArrayList<JSONObject> historial = new ArrayList<>();
	        historial.add(new JSONObject()
	            .put("role", "system")
	            .put("content", "Sos un asistente simpático que responde siempre en español. Sos conciso y directo."));
	        return historial;                              // devolvemos el historial ya inicializado
	    }

	    // ===================== CHATEAR =====================
	    // Mantiene la conversación hasta que el usuario escribe "salir"

	    static void chatear(ArrayList<JSONObject> historial) throws Exception {
	        System.out.println("=== CHAT CON GROQ ===");
	        System.out.println("(escribí 'salir' para terminar)\n");

	        while (true) {                                 // bucle: chateamos hasta que el usuario corte
	            System.out.print("Vos: ");
	            String input = scanner.nextLine();         // leemos lo que escribe el usuario

	            if (input.equalsIgnoreCase("salir")) {     // si escribió "salir", cortamos
	                System.out.println("Groq: ¡Hasta luego!");
	                break;
	            }

	            // Agregamos el mensaje del usuario ANTES de consultar
	            historial.add(new JSONObject()
	                .put("role", "user")
	                .put("content", input));

	            String respuesta = consultarGroq(historial);         // le pasamos la charla y pedimos respuesta
	            System.out.println("Groq: " + wrapTexto(respuesta, 80) + "\n");  // la mostramos formateada

	            // Agregamos la respuesta de la IA DESPUÉS de recibirla (así "recuerda" lo dicho)
	            historial.add(new JSONObject()
	                .put("role", "assistant")
	                .put("content", respuesta));
	        }
	    }

	    // ===================== MAIN =====================
	    // Solo coordina: prepara la IA y arranca la conversación

	    public static void main(String[] args) throws Exception {
	        ArrayList<JSONObject> historial = configurarIA();  // 1) preparo la IA
	        chatear(historial);                                // 2) arranco la conversación
	    
		
	    }

	}
	

}

