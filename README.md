# CT Brothers App

Aplicativo Android para gestão da academia **CT Brothers** (MMA, Boxe, Muay Thai e Jiu-Jitsu).
Permite que os donos controlem alunos, planos, matrículas e pagamentos de forma simples e rápida.

> Projeto em desenvolvimento. Todos os dados de exemplo são fictícios.

## Funcionalidades planejadas

- [x] Cadastro e gestão de alunos (lista, busca, cadastro, edição e situação da matrícula)
- [x] Planos e matrículas por modalidade
- [ ] Controle de pagamentos e inadimplência
- [ ] Dashboard financeiro e de alunos ativos
- [ ] Check-in e grade de aulas
- [ ] Controle de graduações

## Stack

- Kotlin
- Android Views (XML + ViewBinding), com migração planejada para Jetpack Compose
- Arquitetura MVVM + Repository
- Room, Coroutines e Flow
- Hilt (injeção de dependência)
- Navigation Component
- Material Design 3

## Como executar

1. Clone o repositório:
   ```bash
   git clone https://github.com/yurifariasx/ctbrothers-app.git
   ```
2. Abra no Android Studio (versão estável mais recente).
3. Aguarde a sincronização do Gradle e execute em um emulador ou dispositivo (Android 8.0+).

## Versão de testes

Baixe o APK mais recente na página de [Releases](https://github.com/yurifariasx/ctbrothers-app/releases).

Para instalar:
1. Abra o arquivo `.apk` no celular (Android 8.0 ou superior).
2. Permita a instalação de apps desconhecidos quando o Android pedir.
3. Toque em **Instalar** (o aviso do Play Protect é esperado, porque o app não está na loja).

> Os dados ficam armazenados apenas no aparelho. Use dados fictícios nos testes.

## Roadmap

1. Fundação do projeto e arquitetura
2. Cadastro de alunos
3. Planos e matrículas
4. Pagamentos
5. Dashboard
6. Testes e CI
7. Backend na nuvem
8. Migração da UI para Jetpack Compose

## Autor

Yuri Farias Viana
[LinkedIn](https://www.linkedin.com/in/yuri-farias-869851250/) · [GitHub](https://github.com/yurifariasx)