# Mock SPDATA SOAP

## Integração do monitor do Worker

Este projeto mantém o Mock SPDATA existente e integra o monitor `workerhtml` ao endpoint SOAP `enviar`.

Quando o Worker/Safira enviar um resultado para:

```text
http://localhost:8081/ws/resultados
```

o `ResultadosEndpoint` captura o XML SOAP recebido e o grava no `WorkerDataStore`. A página:

```text
http://localhost:8081/ws/workerhtml
```

consulta o último XML a cada segundo e o apresenta na tela.

Não é necessário que o Worker faça um segundo POST para `/mock/worker/receber` para esse fluxo. Esse endpoint continua disponível somente para teste manual.


Servidor MOCK para testes de integração SOAP baseados no manual `SPDATA SGH Versão 25 – Manual Web Service Padrão SPDATA/24 V.03`.

A implementação usa Java 8, Spring Boot 2.7.18 e Spring Web Services. Não existe API REST de negócio. Os endpoints de integração são SOAP.

## Operações

`RecebeRequisicaoSpdata`

Namespace usado pelo exemplo do manual:

`gts`

Endpoint:

`http://localhost:8080/ws/spdata`

WSDL:

`http://localhost:8080/ws/spdata.wsdl`

`enviar`

Namespace:

`http://ws.integracaoresultados.spdata.com.br/`

Endpoint:

`http://localhost:8080/ws/resultados`

WSDL:

`http://localhost:8080/ws/resultados.wsdl`

## Execução

Requisitos: JDK 8 e Maven 3.6+.

```bash
mvn clean test
mvn spring-boot:run
```

ou:

```bash
mvn clean package
java -jar target/mock-spdata-1.0.0.jar
```

## Docker

```bash
docker compose up --build
```

## Configuração

Em `src/main/resources/application.yml`:

```yaml
server:
  port: 8080

spdata:
  expected-password: "123456789725d2f64ee57c3972eb42e07f99d06c"
  expected-cnpj: "46193530000102"
  strict-cnpj: false
  validate-hash: false
  validate-signature: false
  mode: SUCCESS
```

Modos:

`SUCCESS`: processa requisições válidas.

`VALIDATION_ERROR`: força falha de validação na solicitação.

`DUPLICATE_EXAM`: força os exames recebidos como já importados.

`INVALID_PASSWORD`: força senha inválida.

`MISSING_RESULT`: força resultado ausente.

`INVALID_EXAM_CODE`: força erro de tamanho do código do exame.

Hash, PDF e assinatura não são validados nesta versão, conforme solicitado para este MOCK. Os campos continuam aceitos no XML para manter a estrutura externa do contrato.

## Estado de exames importados

O estado é mantido em memória por `ExameImportadoRepository`, usando `Set<Long>`. Quando o mesmo `id` é recebido novamente pela operação `enviar`, o serviço retorna `examesComErro` com o motivo de exame já importado.

O estado é perdido quando a aplicação é reiniciada.

## Request `RecebeRequisicaoSpdata`

```xml
<soapenv:Envelope xmlns:soapenv="http://schemas.xmlsoap.org/soap/envelope/" xmlns:gts="gts">
  <soapenv:Header/>
  <soapenv:Body>
    <gts:RecebeRequisicaoSpdata>
      <Operacao valor="solicitacao" sistema="spdata sgh">
        <solicitacao>
          <acao>I</acao>
          <id_solicitacao>2</id_solicitacao>
          <local_atendimento>1111111111111</local_atendimento>
          <id_paciente>1</id_paciente>
          <nome_paciente>NOME PACIENTE</nome_paciente>
          <data_nascimento>26/06/1975</data_nascimento>
          <sexo>Masculino</sexo>
          <nome_mae>NOME MAE</nome_mae>
          <crm_medico>101010</crm_medico>
          <nome_medico>NOME MEDICO</nome_medico>
          <ufmedico>MG</ufmedico>
          <convenio>2</convenio>
          <exames>
            <acao>I</acao>
            <id_lanc_exame>275957</id_lanc_exame>
            <codigo_exame>FERO</codigo_exame>
            <urgencia>T</urgencia>
            <codigo_material>13</codigo_material>
          </exames>
          <exames>
            <acao>I</acao>
            <id_lanc_exame>276138</id_lanc_exame>
            <codigo_exame>GAST</codigo_exame>
            <urgencia>F</urgencia>
            <codigo_material>13</codigo_material>
          </exames>
        </solicitacao>
      </Operacao>
    </gts:RecebeRequisicaoSpdata>
  </soapenv:Body>
</soapenv:Envelope>
```

Resposta:

```xml
<SOAP-ENV:Envelope xmlns:SOAP-ENV="http://schemas.xmlsoap.org/soap/envelope/">
  <SOAP-ENV:Body>
    <operacao valor="solicitacao">
      <codigo>0</codigo>
      <mensagem>solicitacao recebida</mensagem>
    </operacao>
  </SOAP-ENV:Body>
</SOAP-ENV:Envelope>
```

## Request `enviar` sem laudo

```xml
<soapenv:Envelope xmlns:soapenv="http://schemas.xmlsoap.org/soap/envelope/"
                  xmlns:ws="http://ws.integracaoresultados.spdata.com.br/">
  <soapenv:Header/>
  <soapenv:Body>
    <ws:enviar>
      <senha>123456789725d2f64ee57c3972eb42e07f99d06c</senha>
      <cnpjOrigem>46193530000102</cnpjOrigem>
      <nomeSistemaOrigem>MOCK LABORATORIO</nomeSistemaOrigem>
      <resultados>
        <acao>INSERT</acao>
        <crmProfissionalResponsavel>123456</crmProfissionalResponsavel>
        <nomeProfissionalResponsavel>NOME MEDICO</nomeProfissionalResponsavel>
        <usuarioOrigem>USUARIO_O</usuarioOrigem>
        <idPaciente>10</idPaciente>
        <nomePaciente>XXXXXXXX XXXXX</nomePaciente>
        <exames>
          <codigo>FERO</codigo>
          <dataHora>2026-08-10T12:00:00Z</dataHora>
          <descricao>FERRO SERICO</descricao>
          <id>275957</id>
          <metodo>COLORIMETRICO3</metodo>
          <resultado>20</resultado>
          <unidade>ug/dL</unidade>
          <valorReferencia>10.0 a 40.0 g/dl</valorReferencia>
        </exames>
      </resultados>
    </ws:enviar>
  </soapenv:Body>
</soapenv:Envelope>
```

## Request `enviar` com laudo

```xml
<ws:enviar xmlns:ws="http://ws.integracaoresultados.spdata.com.br/">
  <senha>123456789725d2f64ee57c3972eb42e07f99d06c</senha>
  <cnpjOrigem>46193530000102</cnpjOrigem>
  <nomeSistemaOrigem>MOCK LABORATORIO</nomeSistemaOrigem>
  <resultados>
    <acao>INSERT</acao>
    <idPaciente>10</idPaciente>
    <nomePaciente>XXXXXXXX XXXXX</nomePaciente>
    <laudo>BASE64_DO_PDF</laudo>
    <hashSha512>HASH_DO_LAUDO</hashSha512>
    <exames>
      <codigo>FERO</codigo>
      <dataHora>2026-08-10T12:00:00Z</dataHora>
      <descricao>FERRO SERICO</descricao>
      <id>275957</id>
      <resultado>20</resultado>
    </exames>
  </resultados>
</ws:enviar>
```

Os campos de laudo, hash e assinatura são aceitos, mas não passam por validação nesta versão.

## Request `enviar` com assinatura

```xml
<ws:enviar xmlns:ws="http://ws.integracaoresultados.spdata.com.br/">
  <senha>123456789725d2f64ee57c3972eb42e07f99d06c</senha>
  <cnpjOrigem>46193530000102</cnpjOrigem>
  <nomeSistemaOrigem>MOCK LABORATORIO</nomeSistemaOrigem>
  <resultados>
    <acao>INSERT</acao>
    <idPaciente>10</idPaciente>
    <nomePaciente>XXXXXXXX XXXXX</nomePaciente>
    <laudo>BASE64_DO_PDF</laudo>
    <assinatura>ASSINATURA</assinatura>
    <dataHoraAssinatura>2026-08-10T12:00:00Z</dataHoraAssinatura>
    <chavePublica>CHAVE_PUBLICA</chavePublica>
    <hashSha512>HASH_DO_LAUDO</hashSha512>
    <exames>
      <codigo>FERO</codigo>
      <dataHora>2026-08-10T12:00:00Z</dataHora>
      <descricao>FERRO SERICO</descricao>
      <id>275957</id>
      <resultado>20</resultado>
    </exames>
  </resultados>
</ws:enviar>
```

## Resposta de sucesso

```xml
<ns2:enviarResponse xmlns:ns2="http://ws.integracaoresultados.spdata.com.br/">
  <retorno>
    <examesImportados>275957</examesImportados>
  </retorno>
</ns2:enviarResponse>
```

## Resposta de exame duplicado

```xml
<ns2:enviarResponse xmlns:ns2="http://ws.integracaoresultados.spdata.com.br/">
  <retorno>
    <examesComErro>
      <id>275957</id>
      <motivo>O exame com id 275957 já foi importado</motivo>
    </examesComErro>
  </retorno>
</ns2:enviarResponse>
```

## SOAP Fault

Exemplo para senha ausente:

```xml
<soap:Fault>
  <faultcode>soap:Server</faultcode>
  <faultstring>Senha deve ser informada</faultstring>
</soap:Fault>
```

Exemplo para código inválido:

```xml
<soap:Fault>
  <faultcode>soap:Server</faultcode>
  <faultstring>exames[0].codigo tamanho deve estar entre 1 e 4</faultstring>
</soap:Fault>
```

## SoapUI

Importe os WSDLs:

```text
http://localhost:8080/ws/spdata.wsdl
http://localhost:8080/ws/resultados.wsdl
```

Depois utilize os requests presentes neste README como base.

## Testes

```bash
mvn clean test
```

Os testes cobrem validação, importação, duplicidade e envio de XML SOAP real.

## Estrutura

```text
src/main/java/br/com/mock/spdata
├── config
├── exception
├── model
├── repository
├── service
├── util
├── validation
└── ws
```

`ws` contém somente a camada SOAP.

`service` contém as regras de negócio.

`validation` concentra as regras de validação.

`repository` mantém o estado em memória.

`model` contém os modelos internos.

`config` contém configuração do Spring WS.

## Rastreabilidade

| Requisito | Implementação |
|---|---|
| SOAP | Spring Web Services |
| RecebeRequisicaoSpdata | `RecebeRequisicaoSpdataEndpoint` |
| Solicitação integral | `SolicitacaoService` |
| Validação de campos | `SolicitacaoValidator` |
| Múltiplos exames | `List<ExameSolicitacao>` |
| Resposta código 0/1 | response SOAP |
| enviar | `ResultadosEndpoint` |
| Múltiplos resultados | `List<Resultado>` |
| Múltiplos exames | `List<ExameResultado>` |
| Itens | `List<ItemExame>` |
| Exame duplicado | `ExameImportadoRepository` |
| examesImportados | `RetornoResultados` |
| examesComErro | `ExameErro` |
| SOAP Fault | `SoapFaultConfig` |
| Modos de simulação | `SpdataProperties.SimulationMode` |
| Estado em memória | `ExameImportadoRepository` |
| Docker | `Dockerfile` + `docker-compose.yml` |
| WSDL | `DefaultWsdl11Definition` |
| Hash/PDF/assinatura | aceitos sem validação, conforme solicitação |

## Observações de compatibilidade

O manual apresenta o namespace `gts` no exemplo de `RecebeRequisicaoSpdata`, sem uma URI completa. O MOCK preserva literalmente esse namespace.

O exemplo do manual contém inconsistências XML, incluindo `Id_solicitacao`/`Id_silicitacao` e `acomodação`/`acomodacao`. O parser segue os nomes da tabela do contrato: `id_solicitacao` e `acomodacao`.

O manual não fornece um WSDL oficial. Os WSDLs são derivados das estruturas documentadas e dos exemplos XML.

O campo `ato` permanece opcional no XML e a validação não inventa uma regra para determinar o que é ou não um ato laboratorial, pois essa regra não é formalizada pelo documento.

A implementação não cria endpoints REST para as operações de integração.


## Monitoramento do Worker

A página de monitoramento é integrada ao endpoint SOAP `enviar`. Quando o Worker/Safira envia um resultado para o SPDATA MOCK, o `ResultadosEndpoint` recebe a requisição SOAP, armazena o XML recebido em memória e a página exibe automaticamente o último payload.

Página:

```text
http://localhost:8081/ws/workerhtml
```

O endpoint SOAP de resultados continua sendo:

```text
http://localhost:8081/ws/resultados
```

O monitor consulta:

```text
GET http://localhost:8081/mock/worker/ultimo
```

Para limpar o último payload:

```text
DELETE http://localhost:8081/mock/worker/ultimo
```

Também permanece disponível o endpoint auxiliar:

```text
POST http://localhost:8081/mock/worker/receber
```

Ele pode ser usado para teste manual, mas não é necessário para o fluxo SOAP. No fluxo principal, o payload é capturado diretamente no `ResultadosEndpoint` quando o resultado é enviado ao SPDATA.

O armazenamento é somente em memória e é perdido quando a aplicação é reiniciada.
