# Classes do Sistema

## `Bateria`

### Atributos
- `- {static, final, serialVersionUID} serialVersionUID: long = 1L`
- `+ {static, final} MAX_CARGA: int = 100`
- `+ {static, final} MIN_CARGA: int = 0`
- `- carga: int`

### Métodos
- `~ Bateria()`
- `+ recarregarBateria(): void`
- `+ utilizarCarga(valor: int): void`
- `+ getCarga(): int`

---

## `BicicletaEletrica`

### Atributos
- `- {static, final} TAXA_DESBLOQUEIO: double = 2.00`
- `- {static, final} VALOR_MINUTO: double = 0.30`
- `- {static, final} CONSUMO_POR_MINUTO: int = 1`

### Métodos
- `+ BicicletaEletrica(modelo: String)`
- `+ {override} taxaDesbloqueio(): double`
- `+ {override} getTipo(): TipoVeiculo`
- `+ {override} valorMinuto(): double`
- `+ {override} consumoPorMinuto(): int`

---

## `BicicletaMecanica`

### Atributos
- `+ {static, final} TAXA_DESBLOQUEIO: double = 1.00`
- `+ {static, final} VALOR_MINUTO: double = 0.15`

### Métodos
- `+ BicicletaMecanica(modelo: String)`
- `+ {override} taxaDesbloqueio(): double`
- `+ {override} getTipo(): TipoVeiculo`
- `+ {override} valorMinuto(): double`

---

## `Carteira`

### Atributos
- `- {static, final, serialVersionUID} serialVersionUID: long = 1L`
- `- saldo: double`
- `- operacoes: ArrayList<Operacao>`
- `- {static, final} FORMATO_DATA: DateTimeFormatter`
- `- {static, final} FORMATO_HORA: DateTimeFormatter`

### Métodos
- `+ Carteira()`
- `+ Carteira(saldoInicial: double)`
- `+ recarregar(valor: double): boolean`
- `+ debitar(valor: double): boolean`
- `+ getSaldo(): double`
- `+ {override} gerarExtrato(): List<String>`

---

## `Eletrico`

### Atributos
- `- {static, final} CARGA_MINIMA_VIAGEM: int = 20`
- `- {final} bateria: Bateria`

### Métodos
- `+ Eletrico(modelo: String)`
- `+ {abstract} consumoPorMinuto(): int`
- `+ {override} utilizarVeiculo(): void`
- `+ consumirBateria(minutos: int): void`
- `+ {override} consumirEnergia(minutos: long): void`
- `+ recarregar(): void`
- `+ getCargaBateria(): int`
- `+ getBateria(): Bateria`

---

## `Estacao`

### Atributos
- `- {static, final, serialVersionUID} serialVersionUID: long = 1L`
- `- codigo: int`
- `- {static} contadorEstacao: int = 0`
- `- nome: String`
- `- quantidadeVagas: int`
- `- cep: String`
- `- rua: String`
- `- numero: String`
- `- bairro: String`
- `- cidade: String`
- `- estado: String`
- `- frota: ArrayList<Veiculo>`

### Métodos
- `+ Estacao(nome: String, quantidadeVagas: int, cep: String, rua: String, numero: String, bairro: String, cidade: String, estado: String)`
- `+ estacionarVeiculo(veiculo: Veiculo): boolean`
- `+ procurarVeiculo(codigo: int): Veiculo`
- `+ removerVeiculo(veiculo: Veiculo): boolean`
- `+ desativarVeiculo(veiculo: Veiculo): boolean`
- `+ removerVeiculo(codigo: int): boolean`
- `+ desativarVeiculo(codigo: int): boolean`
- `+ getCodigo(): int`
- `+ {static} getContadorEstacao(): int`
- `+ {static} atualizarContador(codigo: int): void`
- `+ getNome(): String`
- `- setNome(nome: String): void`
- `+ getQuantidadeVagas(): int`
- `- setQuantidadeVagas(quantidadeVagas: int): void`
- `+ getCep(): String`
- `- setCep(cep: String): void`
- `+ getRua(): String`
- `- setRua(rua: String): void`
- `+ getNumero(): String`
- `- setNumero(numero: String): void`
- `+ getBairro(): String`
- `- setBairro(bairro: String): void`
- `+ getCidade(): String`
- `- setCidade(cidade: String): void`
- `+ getEstado(): String`
- `- setEstado(estado: String): void`
- `+ getFrota(): ArrayList<Veiculo>`
- `+ possuiVeiculo(codigo: int): boolean`
- `+ possuiVagaDisponivel(): boolean`
- `+ getQuantidadeVeiculos(): int`
- `+ getEndereco(): String`
- `- formatarCep(): String`

---

## `Extratavel`

### Métodos
- `gerarExtrato(): List<String>`

---

## `Operacao`

### Atributos
- `- {static, final, serialVersionUID} serialVersionUID: long = 1L`
- `- {final} id: UUID`
- `- {final} data: LocalDateTime`
- `- {final} valor: double`
- `- {final} entrada: boolean`
- `- {final} saldoApos: double`

### Métodos
- `+ Operacao(valor: double, entrada: boolean, saldoApos: double)`
- `+ getId(): UUID`
- `+ getData(): LocalDateTime`
- `+ getValor(): double`
- `+ isEntrada(): boolean`
- `+ getSaldoApos(): double`

---

## `PatineteEletrico`

### Atributos
- `- {static, final} TAXA_DESBLOQUEIO: double = 3.00`
- `- {static, final} VALOR_MINUTO: double = 0.40`
- `- {static, final} CONSUMO_POR_MINUTO: int = 2`

### Métodos
- `+ PatineteEletrico(modelo: String)`
- `+ {override} taxaDesbloqueio(): double`
- `+ {override} getTipo(): TipoVeiculo`
- `+ {override} valorMinuto(): double`
- `+ {override} consumoPorMinuto(): int`
- `+ {override} aceitaDesconto(): boolean`

---

## `Plano`

### Atributos
- `- {static, final, serialVersionUID} serialVersionUID: long = 1L`
- `- nome: String`
- `- valor: double`

### Métodos
- `+ Plano(nome: String, valor: double)`
- `+ calcularMensalidade(): double`
- `+ {abstract} calcularViagem(veiculo: Veiculo, minutos: Long): double`
- `+ getNome(): String`
- `+ getValor(): double`

---

## `PlanoAvulso`

### Métodos
- `+ PlanoAvulso()`
- `+ {override} calcularViagem(veiculo: Veiculo, minutos: Long): double`

---

## `PlanoMensal`

### Métodos
- `+ PlanoMensal()`
- `+ {override} calcularViagem(veiculo: Veiculo, minutos: Long): double`

---

## `PlanoUniversitario`

### Métodos
- `+ PlanoUniversitario()`
- `+ {override} calcularViagem(veiculo: Veiculo, minutos: Long): double`

---

## `Plataforma`

### Atributos
- `- {static, final, serialVersionUID} serialVersionUID: long = 1L`
- `- veiculos: ArrayList<Veiculo>`
- `- usuarios: ArrayList<Usuario>`
- `- estacoes: ArrayList<Estacao>`
- `- planos: ArrayList<Plano>`

### Métodos
- `+ Plataforma()`
- `+ enviarVeiculoParaManutencao(veiculo: Veiculo): boolean`
- `+ recarregarVeiculo(veiculo: Veiculo): boolean`
- `+ cadastrarVeiculo(veiculo: Veiculo, estacao: Estacao): boolean`
- `+ removerVeiculo(veiculo: Veiculo): boolean`
- `+ buscarVeiculoPorId(codigo: int): Veiculo`
- `+ getVeiculos(): ArrayList<Veiculo>`
- `+ cadastrarUsuario(usuario: Usuario): boolean`
- `+ removerUsuario(usuario: Usuario): boolean`
- `+ buscarUsuarioPorCpf(cpf: String): Usuario`
- `+ reativarUsuario(usuario: Usuario): void`
- `+ getUsuarios(): ArrayList<Usuario>`
- `+ cadastrarEstacao(estacao: Estacao): boolean`
- `+ removerEstacao(estacao: Estacao): boolean`
- `- buscarEstacaoPorCodigo(codigo: int): Estacao`
- `+ getEstacoes(): ArrayList<Estacao>`
- `+ cadastrarPlano(plano: Plano): boolean`
- `+ removerPlano(plano: Plano): boolean`
- `- buscarPlanoPorNome(nome: String): Plano`
- `+ getPlanos(): ArrayList<Plano>`
- `+ iniciarViagem(usuario: Usuario, veiculo: Veiculo, estacaoPartida: Estacao): boolean`
- `+ encerrarViagem(usuario: Usuario, estacaoChegada: Estacao): Viagem`
- `- existeViagemEmAndamento(veiculo: Veiculo): boolean`
- `+ getViagens(): ArrayList<Viagem>`
- `+ consultarFaturamento(dataInicial: LocalDate, dataFinal: LocalDate): RelatorioFaturamento`

---

## `PlataformaArquivo`

### Atributos
- `- {final} caminhoArquivo: Path`

### Métodos
- `+ PlataformaArquivo(nomeArquivo: String)`
- `+ salvar(plataforma: Plataforma): void` lança `IOException`
- `+ carregar(): Plataforma` lança `IOException, ClassNotFoundException`
- `- atualizarContadores(plataforma: Plataforma): void`

---

## `RelatorioFaturamento`

### Atributos
- `- {static, final, serialVersionUID} serialVersionUID: long = 1L`
- `- {final} resumoPorTipo: Map<TipoVeiculo, ResumoFaturamento>`
- `- {final} quantidadeTotal: long`
- `- {final} valorTotal: BigDecimal`

### Métodos
- `+ RelatorioFaturamento(resumoPorTipo: Map<TipoVeiculo, ResumoFaturamento>, quantidadeTotal: long, valorTotal: BigDecimal)`
- `+ getResumoPorTipo(): Map<TipoVeiculo, ResumoFaturamento>`
- `+ getQuantidadeTotal(): long`
- `+ getValorTotal(): BigDecimal`

---

## `ResumoFaturamento`

### Atributos
- `- {static, final, serialVersionUID} serialVersionUID: long = 1L`
- `- {final} quantidadeViagens: long`
- `- {final} valorArrecadado: BigDecimal`

### Métodos
- `+ ResumoFaturamento(quantidadeViagens: long, valorArrecadado: BigDecimal)`
- `+ getQuantidadeViagens(): long`
- `+ getValorArrecadado(): BigDecimal`

---

## `Usuario`

### Atributos
- `- {static, final, serialVersionUID} serialVersionUID: long = 1L`
- `- {static, final} FORMATO_DATA_HORA: DateTimeFormatter`
- `- cpf: String`
- `- nome: String`
- `- email: String`
- `- telefone: String`
- `- carteira: Carteira`
- `- plano: Plano`
- `- viagens: ArrayList<Viagem>`
- `- contaAtiva: boolean`

### Métodos
- `+ Usuario(cpf: String, nome: String, email: String, telefone: String, plano: Plano)`
- `- {static} telefoneValido(telefone: String): boolean`
- `+ mudarPlano(plano: Plano): boolean`
- `+ getViagemEmAndamento(): Viagem`
- `+ possuiViagemEmAndamento(): boolean`
- `+ iniciarViagem(veiculo: Veiculo, estacaoPartida: Estacao): boolean`
- `+ getCpf(): String`
- `+ setCpf(cpf: String): void`
- `+ getNome(): String`
- `+ setNome(nome: String): void`
- `+ getEmail(): String`
- `+ setEmail(email: String): void`
- `+ getTelefone(): String`
- `+ setTelefone(telefone: String): void`
- `+ getCarteira(): Carteira`
- `+ getPlano(): Plano`
- `+ setPlano(plano: Plano): void`
- `+ getViagens(): ArrayList<Viagem>`
- `+ {override} gerarExtrato(): List<String>`
- `+ addViagem(viagem: Viagem): void`
- `+ isContaAtiva(): boolean`
- `+ setContaAtiva(contaAtiva: boolean): void`

---

## `Veiculo`

### Atributos
- `- {static, final, serialVersionUID} serialVersionUID: long = 1L`
- `- {final} codigo: int`
- `- {static} contadorVeiculo: int = 0`
- `- modelo: String`
- `- status: StatusVeiculo`

### Métodos
- `+ Veiculo(modelo: String)`
- `+ {abstract} taxaDesbloqueio(): double`
- `+ {abstract} getTipo(): TipoVeiculo`
- `+ {abstract} valorMinuto(): double`
- `+ aceitaDesconto(): boolean`
- `+ enviarManutencao(): void`
- `+ disponibilizarVeiculo(): void`
- `+ utilizarVeiculo(): void`
- `+ consumirEnergia(minutos: long): void`
- `+ getCodigo(): int`
- `+ {static} getContadorVeiculo(): int`
- `+ {static} atualizarContador(codigo: int): void`
- `+ getModelo(): String`
- `- setModelo(modelo: String): void`
- `+ getStatus(): StatusVeiculo`

---

## `Viagem`

### Atributos
- `- {static, final, serialVersionUID} serialVersionUID: long = 1L`
- `- {final} codigo: int`
- `- {static} contadorViagem: int = 0`
- `- {final} dataInicio: LocalDateTime`
- `- dataFim: LocalDateTime`
- `- {final} usuario: Usuario`
- `- {final} veiculo: Veiculo`
- `- {final} estacaoPartida: Estacao`
- `- estacaoChegada: Estacao`
- `- valorTotal: double`

### Métodos
- `~ Viagem(usuario: Usuario, veiculo: Veiculo, estacaoPartida: Estacao)`
- `+ encerrarViagem(estacaoChegada: Estacao): boolean`
- `- calcularValorTotal(minutos: long): double`
- `+ calcularDuracao(): long`
- `+ getCodigo(): int`
- `+ {static} getContadorViagem(): int`
- `+ {static} atualizarContador(codigo: int): void`
- `+ isEmAndamento(): boolean`
- `+ getDataInicio(): LocalDateTime`
- `+ getDataFim(): LocalDateTime`
- `+ getUsuario(): Usuario`
- `+ getVeiculo(): Veiculo`
- `+ getEstacaoPartida(): Estacao`
- `+ getEstacaoChegada(): Estacao`
- `+ getValorTotal(): double`

---

## `StatusVeiculo`

### Valores
- `DISPONIVEL`
- `EM_USO`
- `EM_MANUTENCAO`

---

## `TipoVeiculo`

### Valores
- `BICICLETA_MECANICA`
- `BICICLETA_ELETRICA`
- `PATINETE_ELETRICO`

---

# Relações

## Herança

- `BicicletaEletrica` → herda de → `Eletrico`
- `BicicletaMecanica` → herda de → `Veiculo`
- `Eletrico` → herda de → `Veiculo`
- `PatineteEletrico` → herda de → `Eletrico`
- `PlanoAvulso` → herda de → `Plano`
- `PlanoMensal` → herda de → `Plano`
- `PlanoUniversitario` → herda de → `Plano`

## Implementação de Interfaces

- `Bateria` implementa `Serializable`
- `Carteira` implementa `Extratavel` e `Serializable`
- `Estacao` implementa `Serializable`
- `Operacao` implementa `Serializable`
- `Plano` implementa `Serializable`
- `Plataforma` implementa `Serializable`
- `RelatorioFaturamento` implementa `Serializable`
- `ResumoFaturamento` implementa `Serializable`
- `Usuario` implementa `Extratavel` e `Serializable`
- `Veiculo` implementa `Serializable`
- `Viagem` implementa `Serializable`

## Composição

- `Eletrico` possui uma `Bateria`
- `Carteira` possui uma lista de `Operacao`
- `Estacao` possui uma frota de `Veiculo`
- `Plataforma` agrega `Veiculo`, `Usuario`, `Estacao` e `Plano`
- `Usuario` possui uma `Carteira`
- `Usuario` possui uma lista de `Viagem`
- `Viagem` referencia `Usuario`, `Veiculo`, `Estacao` de partida e `Estacao` de chegada

## Associação

- `Usuario` possui um `Plano`
- `BicicletaEletrica` utiliza `TipoVeiculo`
- `BicicletaMecanica` utiliza `TipoVeiculo`
- `PatineteEletrico` utiliza `TipoVeiculo`
- `Veiculo` utiliza `StatusVeiculo` e `TipoVeiculo`
- `RelatorioFaturamento` usa `TipoVeiculo` e `ResumoFaturamento`
- `PlataformaArquivo` persiste e carrega uma `Plataforma`

## Dependência

- `Plano` e seus subclasses calculam viagens usando `Veiculo`
- `Usuario` inicia viagens usando `Veiculo` e `Estacao`
- `Viagem` calcula o valor pela combinação de `Usuario`, `Veiculo` e `Plano`
- `Plataforma` consulta faturamento por meio de `Viagem`, `RelatorioFaturamento` e `ResumoFaturamento`
