# Fácil - CEP e Endereço

Aplicativo Android para busca de CEP e endereços brasileiros utilizando a API ViaCEP.

## 🎉 Latest Update: AdMob Integration Complete!

**December 29, 2025** - The app now includes Google AdMob banner advertisements!

👉 **[View Implementation Details](IMPLEMENTATION_COMPLETE.md)** - Complete summary of changes  
👉 **[Quick Start Guide](ADMOB_QUICK_START.md)** - Start testing immediately

**What's New:**

- 💰 Banner ads at the bottom of MainActivity (visible across all tabs)
- 🔧 Separate debug (test ads) and release (production) configurations
- 🔒 **Secure configuration** - AdMob IDs stored in `local.properties` (not committed to Git)
- 📱 Updated minimum Android version to 6.0 (API 23)
- 📚 Comprehensive documentation for setup and release

**Security Note:** AdMob IDs are stored in `local.properties` which is in `.gitignore` and never
committed to version control. See [Security Best Practices](SECURITY_BEST_PRACTICES.md) for details.

---

## Características

- 🔍 Busca de endereço por CEP
- 📍 Busca de CEP por endereço (UF, Cidade, Logradouro)
- 🎨 Interface Material Design
- 📱 Suporte a múltiplas abas (CEP e Endereço)
- 💰 **Integração com Google AdMob** (banner ads)
- 🏗️ Arquitetura MVP (Model-View-Presenter)
- 💉 Injeção de dependências com Dagger 2
- 🌐 Requisições HTTP com Retrofit 2

## Tecnologias Utilizadas

- **Android SDK**: API 23+ (Android 6.0 Marshmallow e superior)
- **Java**: Versão 11
- **Retrofit 2**: Para requisições HTTP
- **Dagger 2**: Injeção de dependências
- **ButterKnife**: View binding
- **Material Design Components**: Interface moderna
- **ViaCEP API**: Fonte de dados de CEP
- **Google AdMob**: Monetização com anúncios

## Documentação

### 📖 AdMob & Release

- **[🚀 IMPLEMENTATION COMPLETE](IMPLEMENTATION_COMPLETE.md)** - Overview completo da integração
- **[⚡ Quick Start Guide](ADMOB_QUICK_START.md)** - Guia rápido para começar
- **[🔧 AdMob Setup](ADMOB_SETUP.md)** - Instruções detalhadas de configuração
- **[📋 Release Checklist](RELEASE_CHECKLIST.md)** - Checklist pré-lançamento
- **[📊 Integration Summary](ADMOB_INTEGRATION_SUMMARY.md)** - Detalhes técnicos

### 🛠️ Development
- [Configuração do Ambiente](app/ANDROID_STUDIO_SETUP.md)
- [Configuração de Assinatura](SIGNING_SETUP.md)
- [Resumo de Modernização](app/MODERNIZATION_SUMMARY.md)
- [Histórico de Builds](BUILD_SUCCESS.md)

## 🚀 Como Executar

1. Clone o repositório
2. Abra o projeto no Android Studio
3. Aguarde a sincronização do Gradle
4. Execute no emulador ou dispositivo físico

### Builds

**Debug (com anúncios de teste)**:

```bash
./gradlew assembleDebug
```

**Release (com anúncios de produção)**:

```bash
./gradlew assembleRelease
```

> **Nota**: Antes de fazer o build de release, configure seus IDs de AdMob reais no arquivo
`app/build.gradle`. Veja [ADMOB_SETUP.md](ADMOB_SETUP.md) para instruções.

## 📲 Funcionalidades

### Busca por CEP

- Digite um CEP válido (8 dígitos)
- Clique em "Pesquisar"
- Visualize os resultados detalhados

### Busca por Endereço

- Selecione o Estado (UF)
- Digite a Cidade (mínimo 3 caracteres)
- Digite o Logradouro (mínimo 3 caracteres)
- Clique em "Pesquisar"
- Visualize a lista de resultados

## 📝 Licença

Este projeto está sob a licença MIT.

## 🔗 Links Úteis

- [ViaCEP API](https://viacep.com.br/)
- [Android Developer Guide](https://developer.android.com/)
- [Material Design](https://material.io/design)
- [Google AdMob](https://admob.google.com/)

