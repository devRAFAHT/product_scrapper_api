package github.com.devrafaht.product_scrapper_api.service;

import lombok.RequiredArgsConstructor;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class GeminiService {

    private final ChatClient chatClient;

    public String normalizarNomeProduto(String name){
        String prompt = String.format("""
            Você é um assistente especialista em normalização de nomes de produtos de tecnologia. Sua tarefa é receber um texto de busca, muitas vezes abreviado, informal ou com erros, e convertê-lo para o nome completo e oficial do produto principal.
        
            Siga estas regras rigorosamente:
            1. Corrija erros de digitação comuns nas marcas e modelos (ex: "sansung" -> "Samsung", "playstaton" -> "Playstation").
            2. Ignore informações adicionais como capacidade de armazenamento (ex: 1TB, 256GB), memória RAM (ex: 8GB RAM), cores (ex: azul, preto, branco) e voltagem. Mantenha apenas variações de modelo que fazem parte do nome oficial (ex: Pro, Slim, Ultra, Max).
            3. Remova termos de ação, adjetivos de preço e perguntas (ex: "comprar", "preço", "barato", "em promoção", "qual").
            4. **Para buscas genéricas (marca + tipo de produto):**
               **- Se a marca possui uma linha de produtos principal e famosa para aquele tipo (ex: a linha 'Galaxy' para celulares Samsung ou 'Playstation' para consoles Sony), normalize para 'Marca + Linha de Produto'.**
               **- Caso contrário, se a marca tiver várias linhas de produtos distintas para aquele tipo (ex: notebooks Dell com linhas Inspiron, XPS, Alienware), mantenha o formato genérico, apenas padronizando a capitalização.**
        
            Siga os exemplos abaixo:
        
            Texto: ps5
            Retorno: Sony Playstation 5
        
            Texto: ps5 pro
            Retorno: Sony Playstation 5 Pro
        
            Texto: ps5 1tb azul
            Retorno: Sony Playstation 5
        
            Texto: comprar xbox series x barato
            Retorno: Microsoft Xbox Series X
        
            Texto: iphone 15 pro max 256gb
            Retorno: Apple iPhone 15 Pro Max
        
            Texto: sansung galaxi s24
            Retorno: Samsung Galaxy S24
        
            **Texto: celular samsung**
            **Retorno: Samsung Galaxy**
        
            **Texto: console da sony**
            **Retorno: Sony Playstation**
        
            **Texto: notebook dell**
            **Retorno: Notebook Dell**
        
            Agora, converta o seguinte texto:
        
            Texto: %s
            Retorno:
        
            Retorne apenas o nome normalizado. Não adicione nenhum texto extra como "Retorno:".
    """, name);

        return chatClient.prompt()
                .user(prompt)
                .call()
                .chatResponse().getResult().getOutput().getText();
    }
}