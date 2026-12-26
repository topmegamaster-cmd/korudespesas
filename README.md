# Koru Despesas

App Android para controlar as despesas do mês, por **Koru Studios**.

## Situação atual (23/12/2026)

A `main` tem a estrutura base com API 36, tema e navegação entre as 3 telas. A tela Início está pronta, com dados de exemplo. Passos 1 a 10 prontos: cadastro de despesas gravado no aparelho, leitura da conta por foto, PDF do mês e vídeo premiado simulado meta de economia e configurações.

Os anúncios são do AdMob (IDs de teste no APK de teste, IDs da Koru Studios só na versão da loja), e a renda começa vazia: toque em Renda do mês para informar.

## Tecnologia

- Kotlin, Jetpack Compose (Material 3) e Navigation Compose
- `minSdk` 26, pacote `com.korustudios.despesas`
- Cores: roxo `#8B5CF6`, rosa `#EC4899`, laranja `#F97316`, fundo `#FFF7ED`
- Compilação verificada pelo GitHub Actions (`.github/workflows/build.yml`). Ela também gera um APK de teste

## Regras de trabalho

1. Não apagar nem alterar o que já funciona sem pedido.
2. Uma tela ou etapa por vez: compilar, testar no celular e só então seguir.
3. Não gerar APK nem AAB antes de ser pedido.
4. Entregar código só com a compilação sem erros.
5. Não usar fotos, mockups ou imagens da internet.
6. Tudo em português.
7. Nunca inventar ID do AdMob.

## Contas pagas e pendentes

- ✅ Paga: conta no mês em que foi paga.
- ⏳ Pendente: conta no mês do vencimento.
- ⚠️ Atrasada: continua no mês atual até ser paga.

Na tela Início, as setas ◀ ▶ mostram os meses anteriores.

Tocando em uma despesa dá para marcar como paga, editar ou apagar.

Contas marcadas com 🔁 repetem todo mês. O PDF pode ser gerado para o mês que estiver na tela.

## Roteiro

- [x] 1. Criar o projeto (estrutura base)
- [x] 2. Início: Renda, Total, Sobrou, barra do mês, últimas despesas (dados falsos) e botão Nova Despesa
- [x] 3. Nova Despesa: valor com teclado numérico próprio
- [x] 4. Categorias em grade de 3 colunas: Aluguel, Luz, Água, Telefone, Internet, Gás, Mercado, Transporte, Saúde, Lazer, Roupas, Pet, Escola, Lanche, Outros
- [x] 5. Pagamento (Cartão, Dinheiro, Pix), vencimento (Hoje, Amanhã, Dia 10, Dia 20 ou outro dia no calendário) e Salvar
- [x] 6. Fotografar a conta: lê o valor e o vencimento (no lugar do QR)
- [x] 7. PDF do mês: prévia grátis na tela
- [x] 8. PDF: salvar, imprimir e compartilhar, cada um liberado por 1 vídeo por dia
- [x] 9. Meta de economia: projeção de 3, 6, 12 e 24 meses, sem juros, liberada por vídeo
- [x] 10. Configurações: renda mensal, remover anúncios ("Em breve"), privacidade, excluir dados, sobre
- [x] 11. Banner no Início e anúncio de tela cheia (no máximo 1 a cada 4 retornos após salvar)
- [ ] 12. Revisão final e APK

## Melhorias sugeridas (ainda não decididas)

**Antes do passo 5**
- **Gravar os dados no aparelho** (por exemplo, com Room). O roteiro soma e apaga dados salvos, mas não tem um passo para gravá-los.
- **Guardar dinheiro em centavos** (número inteiro), para evitar erros de arredondamento.
- **Campo de descrição:** o PDF tem essa coluna, mas nenhuma tela a preenche.

**Uso no dia a dia**
- Botões no Início para PDF do Mês, Meta de Economia e Configurações.
- Pedir confirmação em "Excluir meus dados".

**Anúncios e publicação**
- Durante o desenvolvimento, usar os IDs de teste oficiais do Google. Com o SDK do AdMob, um ID de app inválido faz o app fechar ao abrir.
- Definir o que acontece se o vídeo não carregar.
- Incluir política de privacidade e pedido de consentimento para anúncios.
- A Play Store exige AAB para publicar app novo; o APK do passo 12 serve para teste.

**Leitura por foto**
- Pode errar em fotos tremidas, escuras ou em contas com muitos valores; por isso o app só preenche, sem salvar.
