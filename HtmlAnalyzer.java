import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;
import java.util.Stack;

public class HtmlAnalyzer {
    public static void main(String[] args) {
        // Validação do argumento de entrada
        if (args.length == 0) return;
        String urlString = args[0];

        try {
            URL url = new URL(urlString);
            
            /* Cast Explícito: O método openConnection() retorna uma URLConnection genérica.
             * Convertemos para HttpURLConnection para acessar funcionalidades específicas 
             * do protocolo HTTP, como definição de métodos e leitura de status codes.
             */
            HttpURLConnection connection = (HttpURLConnection) url.openConnection();
            connection.setRequestMethod("GET");
            connection.setConnectTimeout(5000);
            connection.setReadTimeout(5000);

            // Valida se a página está acessível (HTTP 200 OK)
            int responseCode = connection.getResponseCode();
            if (responseCode != 200) {
                System.out.println("URL connection error");
                return;
            }

            // Leitura do conteúdo HTML e armazenamento em lista para processamento
            BufferedReader in = new BufferedReader(new InputStreamReader(connection.getInputStream()));
            String inputLine;
            List<String> htmlLines = new ArrayList<>();

            while ((inputLine = in.readLine()) != null) {
                String trimmedLine = inputLine.trim();
                if (!trimmedLine.isEmpty()) {
                    htmlLines.add(trimmedLine);
                }
            }
            in.close();

            // Inicia a análise de profundidade e estrutura do HTML
            analyzeHtml(htmlLines);

        } catch (IOException e) {
            // Captura falhas de rede, DNS ou timeout
            System.out.println("URL connection error");
        }
    }

    private static void analyzeHtml(List<String> lines) {
        /* O uso de uma Stack (Pilha) permite validar o aninhamento das tags (LIFO)
         * e calcular a profundidade atual baseada no tamanho da pilha.
         */
        Stack<String> tagStack = new Stack<>();
        int maxDepth = -1; 
        String deepestText = null;

        for (String line : lines) {
            // Caso 1: Tag de Fechamento (ex: </span>)
            if (line.startsWith("</")) {
                // Erro: Tentativa de fechar tag com a pilha vazia
                if (tagStack.isEmpty()) {
                    System.out.println("malformed HTML");
                    return;
                }
                
                // Extração do nome da tag para validação (removendo "</" e ">")
                String closingTag = line.substring(2, line.length() - 1);
                String lastOpenedTag = tagStack.pop();
                
                // Erro: A tag que está fechando não corresponde à última tag aberta
                if (!lastOpenedTag.equals(closingTag)) {
                    System.out.println("malformed HTML");
                    return;
                }
            } 
            // Caso 2: Tag de Abertura (ex: <div>)
            else if (line.startsWith("<")) {
                // Extração do nome da tag (removendo "<" e ">")
                String tagName = line.substring(1, line.length() - 1);
                tagStack.push(tagName);
            } 
            // Caso 3: Conteúdo de Texto
            else {
                int currentDepth = tagStack.size();
                
                /* Se a profundidade atual for maior que a máxima registrada, atualizamos o recordista.
                 * Mantemos a primeira ocorrência em caso de empate (uso do operador estritamente maior '>').
                 */
                if (currentDepth > maxDepth) {
                    maxDepth = currentDepth;
                    deepestText = line;
                }
            }
        }

        // Validação final: Se a pilha não estiver vazia, o HTML possui tags não fechadas
        if (!tagStack.isEmpty()) {
            System.out.println("malformed HTML");
            return;
        }

        // Saída do texto de maior profundidade, se houver
        if (deepestText != null) {
            System.out.println(deepestText);
        }
    }
}