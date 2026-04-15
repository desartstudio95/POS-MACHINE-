# Sistema On-Ramp POS Android (NOVO 8210)

Este sistema permite pagamentos On-Ramp (Fiat -> Crypto/Trading) diretamente de um terminal POS Android.

## Estrutura do Projeto

- `/server.ts`: Backend Node.js + Express (API e Webhooks).
- `/src/db/schema.sql`: Estrutura do banco de dados PostgreSQL.
- `/android-pos-app/`: Código fonte da aplicação Android em Kotlin.

## Configuração do Backend

1. Instale as dependências:
   ```bash
   npm install
   ```
2. Configure o arquivo `.env` com suas chaves de API (Flutterwave, Binance).
3. Execute o servidor:
   ```bash
   npm run dev
   ```

## Configuração da App Android

1. Abra o diretório `/android-pos-app` no Android Studio.
2. No arquivo `ApiClient.kt`, altere `BASE_URL` para o endereço do seu servidor.
3. Certifique-se de que a `API_KEY` no `ApiClient.kt` coincide com a do backend.
4. Compile e instale o APK no terminal NOVO 8210.

## Fluxo de Operação

1. **POS**: Operador insere o valor e escolhe o método (Mobile Money, Cartão ou Crypto).
2. **Backend**: Cria a transação na Flutterwave ou gera um QR Code Crypto e retorna o link/QR Code.
3. **POS**: Exibe o QR Code ou instruções de pagamento.
4. **Cliente**: Realiza o pagamento.
5. **Backend**: Recebe o Webhook de confirmação e executa a ação de trading via Binance.
6. **POS**: Detecta a mudança de status via polling e permite a impressão do recibo.

## Segurança

- Comunicação via HTTPS.
- Validação de API Key em todos os requests do POS.
- Validação de assinatura de Webhooks (Flutterwave).
- Logs detalhados de todas as transações.
