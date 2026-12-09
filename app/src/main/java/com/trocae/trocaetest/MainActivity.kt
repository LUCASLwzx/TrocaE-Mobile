package com.trocae.trocaetest

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.snapshots.SnapshotStateList
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.painter.ColorPainter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import java.util.Locale
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.ui.text.style.TextOverflow

// ======================= CORES (Amazônia) =======================
private val VerdeFloresta = Color(0xFF1B5E3A)
private val Acai = Color(0xFF5B2A86)
private val Castanha = Color(0xFF8A5A2B)
private val AreiaRio = Color(0xFFF6F3EC)
private val RioNegro = Color(0xFF14232B)
private val Cinza = Color(0xFF5B6B62)

private val Esquema = lightColorScheme(
    primary = VerdeFloresta, onPrimary = Color.White,
    secondary = Acai, onSecondary = Color.White,
    tertiary = Castanha, background = AreiaRio,
    surface = Color.White, onBackground = RioNegro, onSurface = RioNegro
)

@Composable
fun TemaAmazonia(content: @Composable () -> Unit) =
    MaterialTheme(colorScheme = Esquema, content = content)

// ======================= MODELO =======================
enum class Modalidade(val rotulo: String) { VENDA("Venda"), TROCA("Troca"), DOACAO("Doação") }
enum class StatusAnuncio(val rotulo: String) {
    ATIVO("Disponível"), FINALIZADO("Finalizado"), EXCLUIDO("Excluído")
}

data class Usuario(val nome: String, val email: String, val senha: String, val whatsapp: String)

data class Anuncio(
    val id: Int, val titulo: String, val descricao: String, val categoria: String,
    val condicao: String, val modalidade: Modalidade, val preco: String?,
    val desejaReceber: String?, val bairro: String, val imagens: List<String>,
    val status: StatusAnuncio, val donoEmail: String
)

private const val CDN = "https://res.cloudinary.com/hy59eugf/image/upload/c_limit,w_600,q_auto,f_auto/"
private const val MASCOTE = "https://trocae-website-production.up.railway.app/img/mascote/preguica-sacola-galho.webp"
private const val SLOGAN = "Da Amazônia, novas histórias florescem."

private val categorias = listOf(
    "Todos", "Crianças e bebês", "Móveis", "Roupas e acessórios", "Eletrônicos", "Livros e estudos"
)
private val condicoes = listOf("Novo", "Seminovo", "Usado")

// ======================= "BANCO" EM MEMÓRIA (demonstração) =======================
// Na versão final, tudo isto vem da API (Retrofit). Senha em texto só aqui, na demo.
object Repo {
    val usuarios: SnapshotStateList<Usuario> = mutableStateListOf(
        Usuario("Usuário Demo", "demo@trocae.com", "123456", ""),
        Usuario("Loja Maria", "loja@trocae.com", "123456", "92988880000")
    )
    var logado by mutableStateOf<Usuario?>(null)
    private var proximoId = 100

    val anuncios: SnapshotStateList<Anuncio> = mutableStateListOf(
        Anuncio(1, "Bolsa de gatinho", "Bolsa infantil em ótimo estado, pouco usada.", "Crianças e bebês",
            "Seminovo", Modalidade.DOACAO, null, null, "Alvorada",
            listOf(CDN + "v1794964526/trocae/produtos/fu0fy1nqk1z92bp3n6og.jpg"),
            StatusAnuncio.ATIVO, "loja@trocae.com"),
        Anuncio(2, "Sapatilha Mary Jane", "Sapatilha confortável, tamanho 36.", "Roupas e acessórios",
            "Usado", Modalidade.VENDA, "R$ 98,00", null, "Compensa II",
            listOf(CDN + "v1794964237/trocae/produtos/xiq8x7rmkknd0gqmfrdp.jpg"),
            StatusAnuncio.ATIVO, "loja@trocae.com"),
        Anuncio(3, "Sapato", "Sapato social, bem conservado.", "Roupas e acessórios",
            "Usado", Modalidade.VENDA, "R$ 85,50", null, "Centro",
            listOf(CDN + "v1794855052/trocae/produtos/rc9av7iae3qjc2axtibn.jpg"),
            StatusAnuncio.ATIVO, "loja@trocae.com"),
        Anuncio(4, "Cama de gato", "Cama para gato, lavável.", "Crianças e bebês",
            "Seminovo", Modalidade.TROCA, null, "Ração ou brinquedos para pet", "São José",
            listOf(CDN + "v1795016502/trocae/produtos/izsrx7ixredebcpdcq52.webp"),
            StatusAnuncio.FINALIZADO, "loja@trocae.com"),
        Anuncio(5, "Espelho reluzente", "Espelho decorativo para sala.", "Móveis",
            "Usado", Modalidade.DOACAO, null, null, "Centro",
            listOf(CDN + "v1794966261/trocae/produtos/w1xkkevssjpomp1j221x.png"),
            StatusAnuncio.FINALIZADO, "loja@trocae.com")
    )

    fun cadastrar(nome: String, email: String, whats: String, senha: String, confirma: String): String? {
        val e = email.trim().lowercase()
        return when {
            nome.trim().length < 2 -> "Informe seu nome."
            !e.contains("@") || !e.contains(".") -> "Informe um e-mail válido."
            usuarios.any { it.email == e } -> "Já existe uma conta com esse e-mail."
            senha.length < 6 -> "A senha deve ter ao menos 6 caracteres."
            senha != confirma -> "As senhas não conferem."
            else -> {
                val u = Usuario(nome.trim(), e, senha, whats.filter { it.isDigit() })
                usuarios.add(u); logado = u; null
            }
        }
    }

    fun entrar(email: String, senha: String): Boolean {
        val u = usuarios.firstOrNull { it.email == email.trim().lowercase() && it.senha == senha }
        logado = u
        return u != null
    }

    fun salvarWhatsapp(w: String) {
        val u = logado ?: return
        val novo = u.copy(whatsapp = w.filter { it.isDigit() })
        val i = usuarios.indexOfFirst { it.email == u.email }
        if (i >= 0) usuarios[i] = novo
        logado = novo
    }

    fun publicar(a: Anuncio) { anuncios.add(0, a.copy(id = proximoId++)) }

    fun mudarStatus(id: Int, s: StatusAnuncio) {
        val i = anuncios.indexOfFirst { it.id == id }
        if (i >= 0) anuncios[i] = anuncios[i].copy(status = s)
    }

    fun dono(a: Anuncio): Usuario? = usuarios.firstOrNull { it.email == a.donoEmail }
}

// ======================= NAVEGAÇÃO =======================
sealed interface Tela {
    data object Login : Tela
    data object Cadastro : Tela
    data object Principal : Tela
    data object Publicar : Tela
    data class Detalhes(val id: Int) : Tela
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { TemaAmazonia { AppTrocae() } }
    }
}

@Composable
fun AppTrocae() {
    var tela by remember { mutableStateOf<Tela>(Tela.Login) }
    var aba by rememberSaveable { mutableStateOf(0) }

    when (val t = tela) {
        Tela.Login -> TelaLogin(
            onEntrou = { tela = Tela.Principal },
            onCadastro = { tela = Tela.Cadastro }
        )
        Tela.Cadastro -> {
            BackHandler { tela = Tela.Login }
            TelaCadastro(onVoltar = { tela = Tela.Login }, onConcluido = { tela = Tela.Principal })
        }
        Tela.Principal -> Principal(
            aba = aba, onAba = { aba = it },
            onAbrir = { tela = Tela.Detalhes(it) },
            onPublicar = { tela = Tela.Publicar },
            onSair = { Repo.logado = null; aba = 0; tela = Tela.Login }
        )
        Tela.Publicar -> {
            BackHandler { tela = Tela.Principal }
            TelaPublicar(onVoltar = { tela = Tela.Principal }, onPublicado = { aba = 1; tela = Tela.Principal })
        }
        is Tela.Detalhes -> {
            BackHandler { tela = Tela.Principal }
            TelaDetalhes(id = t.id, onVoltar = { tela = Tela.Principal })
        }
    }
}

// ======================= COMPONENTES COMUNS =======================
@Composable
fun Campo(
    label: String, valor: String, aoMudar: (String) -> Unit,
    senha: Boolean = false, teclado: KeyboardType = KeyboardType.Text, linhas: Int = 1
) {
    OutlinedTextField(
        value = valor, onValueChange = aoMudar, label = { Text(label) },
        singleLine = linhas == 1, minLines = linhas,
        visualTransformation = if (senha) PasswordVisualTransformation() else VisualTransformation.None,
        keyboardOptions = KeyboardOptions(keyboardType = teclado),
        modifier = Modifier.fillMaxWidth()
    )
}

@Composable
fun Chip(texto: String, ativo: Boolean, onClick: () -> Unit) {
    Text(
        texto,
        color = if (ativo) Color.White else RioNegro,
        fontSize = 13.sp, fontWeight = FontWeight.SemiBold,
        modifier = Modifier
            .clip(RoundedCornerShape(20.dp))
            .background(if (ativo) VerdeFloresta else Color.White)
            .clickable { onClick() }
            .padding(horizontal = 14.dp, vertical = 8.dp)
    )
}

@Composable
fun Cabecalho() {
    Row(
        Modifier.fillMaxWidth().background(VerdeFloresta).statusBarsPadding().padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        AsyncImage(model = MASCOTE, contentDescription = "Mascote bicho-preguiça", modifier = Modifier.size(52.dp))
        Spacer(Modifier.width(12.dp))
        Column {
            Text("trocaê", color = Color.White, fontSize = 26.sp, fontWeight = FontWeight.ExtraBold)
            Text(SLOGAN, color = Color.White, fontSize = 12.sp)
        }
    }
}

@Composable
fun Foto(model: Any?, modifier: Modifier) {
    AsyncImage(
        model = ImageRequest.Builder(LocalContext.current).data(model).crossfade(true).build(),
        contentDescription = null, contentScale = ContentScale.Crop,
        placeholder = ColorPainter(Color(0xFFE3EDE6)), error = ColorPainter(Color(0xFFE3EDE6)),
        modifier = modifier
    )
}

@Composable
fun SeloStatus(status: StatusAnuncio) {
    val (fundo, letra) = when (status) {
        StatusAnuncio.ATIVO -> Color(0xFFE3F3EA) to Color(0xFF14653A)
        StatusAnuncio.FINALIZADO -> Color(0xFFE8E8E8) to Color(0xFF4A4A4A)
        StatusAnuncio.EXCLUIDO -> Color(0xFFFBE4E4) to Color(0xFF9B1C1C)
    }
    Text(
        status.rotulo, color = letra, fontSize = 11.sp, fontWeight = FontWeight.Bold,
        modifier = Modifier.background(fundo, RoundedCornerShape(8.dp)).padding(horizontal = 8.dp, vertical = 3.dp)
    )
}

@Composable
fun VazioComMascote(mensagem: String) {
    Column(Modifier.padding(32.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        AsyncImage(model = MASCOTE, contentDescription = null, modifier = Modifier.size(110.dp))
        Text(mensagem, textAlign = TextAlign.Center, color = Cinza)
        Text(SLOGAN, textAlign = TextAlign.Center, color = Acai, fontSize = 13.sp)
    }
}

fun textoPreco(a: Anuncio) = when (a.modalidade) {
    Modalidade.VENDA -> a.preco ?: ""
    Modalidade.DOACAO -> "Grátis"
    Modalidade.TROCA -> "Aceita troca"
}

// ======================= LOGIN / CADASTRO =======================
@Composable
fun TelaLogin(onEntrou: () -> Unit, onCadastro: () -> Unit) {
    var email by remember { mutableStateOf("") }
    var senha by remember { mutableStateOf("") }
    var erro by remember { mutableStateOf<String?>(null) }

    Column(
        Modifier.fillMaxSize().background(AreiaRio).statusBarsPadding().navigationBarsPadding()
            .verticalScroll(rememberScrollState()).padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(Modifier.height(24.dp))
        AsyncImage(model = MASCOTE, contentDescription = null, modifier = Modifier.size(130.dp))
        Text("trocaê", fontSize = 34.sp, fontWeight = FontWeight.ExtraBold, color = VerdeFloresta)
        Text(SLOGAN, fontSize = 13.sp, color = Acai, textAlign = TextAlign.Center)
        Spacer(Modifier.height(24.dp))
        Campo("E-mail", email, { email = it }, teclado = KeyboardType.Email)
        Spacer(Modifier.height(10.dp))
        Campo("Senha", senha, { senha = it }, senha = true)
        erro?.let { Text(it, color = Color(0xFF9B1C1C), modifier = Modifier.padding(top = 8.dp)) }
        Spacer(Modifier.height(16.dp))
        Button(
            onClick = { if (Repo.entrar(email, senha)) onEntrou() else erro = "E-mail ou senha incorretos." },
            modifier = Modifier.fillMaxWidth().height(50.dp)
        ) { Text("Entrar") }
        TextButton(onClick = onCadastro) { Text("Não tenho conta · Criar conta") }
        Text("Teste: demo@trocae.com / 123456", fontSize = 12.sp, color = Cinza)
    }
}

@Composable
fun TelaCadastro(onVoltar: () -> Unit, onConcluido: () -> Unit) {
    var nome by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var whats by remember { mutableStateOf("") }
    var senha by remember { mutableStateOf("") }
    var confirma by remember { mutableStateOf("") }
    var erro by remember { mutableStateOf<String?>(null) }

    Column(
        Modifier.fillMaxSize().background(AreiaRio).statusBarsPadding().navigationBarsPadding()
            .verticalScroll(rememberScrollState()).padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        TextButton(onClick = onVoltar) { Text("← Voltar") }
        Text("Criar conta", fontSize = 26.sp, fontWeight = FontWeight.ExtraBold, color = VerdeFloresta)
        Campo("Nome", nome, { nome = it })
        Campo("E-mail", email, { email = it }, teclado = KeyboardType.Email)
        Campo("WhatsApp (opcional)", whats, { whats = it }, teclado = KeyboardType.Phone)
        Campo("Senha", senha, { senha = it }, senha = true)
        Campo("Confirmar senha", confirma, { confirma = it }, senha = true)
        erro?.let { Text(it, color = Color(0xFF9B1C1C)) }
        Button(
            onClick = {
                val r = Repo.cadastrar(nome, email, whats, senha, confirma)
                if (r == null) onConcluido() else erro = r
            },
            modifier = Modifier.fillMaxWidth().height(50.dp)
        ) { Text("Cadastrar") }
    }
}

// ======================= PRINCIPAL (Início / Perfil) =======================
@Composable
fun Principal(
    aba: Int, onAba: (Int) -> Unit, onAbrir: (Int) -> Unit,
    onPublicar: () -> Unit, onSair: () -> Unit
) {
    Scaffold(
        containerColor = AreiaRio,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        bottomBar = {
            NavigationBar {
                NavigationBarItem(
                    selected = aba == 0, onClick = { onAba(0) },
                    icon = { Icon(Icons.Default.Home, contentDescription = null) }, label = { Text("Início") })
                NavigationBarItem(
                    selected = false, onClick = onPublicar,
                    icon = { Icon(Icons.Default.Add, contentDescription = null) }, label = { Text("Publicar") })
                NavigationBarItem(
                    selected = aba == 1, onClick = { onAba(1) },
                    icon = { Icon(Icons.Default.Person, contentDescription = null) }, label = { Text("Perfil") })
            }
        }
    ) { padding ->
        Box(Modifier.padding(padding).fillMaxSize()) {
            if (aba == 0) Home(onAbrir) else Perfil(onAbrir, onSair)
        }
    }
}

@Composable
fun Home(onAbrir: (Int) -> Unit) {
    var busca by remember { mutableStateOf("") }
    var cat by remember { mutableStateOf("Todos") }
    var mod by remember { mutableStateOf<Modalidade?>(null) }

    Column(Modifier.fillMaxSize()) {
        Cabecalho()
        Column(Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
            Campo("Buscar produtos", busca, { busca = it })
        }
        LazyRow(contentPadding = PaddingValues(horizontal = 16.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(categorias) { c -> Chip(c, c == cat) { cat = c } }
        }
        Spacer(Modifier.height(8.dp))
        LazyRow(contentPadding = PaddingValues(horizontal = 16.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            item { Chip("Todas", mod == null) { mod = null } }
            items(Modalidade.values().toList()) { m -> Chip(m.rotulo, mod == m) { mod = m } }
        }
        val lista = Repo.anuncios.filter {
            it.status != StatusAnuncio.EXCLUIDO &&
                    (cat == "Todos" || it.categoria == cat) &&
                    (mod == null || it.modalidade == mod) &&
                    it.titulo.contains(busca.trim(), ignoreCase = true)
        }
        Box(Modifier.weight(1f)) {
            if (lista.isEmpty()) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    VazioComMascote("Nenhum anúncio encontrado")
                }
            } else {
                LazyVerticalGrid(
                    columns = GridCells.Fixed(2), contentPadding = PaddingValues(16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) { items(lista, key = { it.id }) { CardAnuncio(it) { onAbrir(it.id) } } }
            }
        }
    }
}

@Composable
fun CardAnuncio(a: Anuncio, onClick: () -> Unit) {
    val encerrado = a.status != StatusAnuncio.ATIVO
    Card(
        modifier = Modifier.clickable { onClick() },
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(3.dp)
    ) {
        Box {
            Foto(a.imagens.firstOrNull(), Modifier.fillMaxWidth().aspectRatio(1.05f))
            if (encerrado) {
                Box(
                    Modifier.matchParentSize().background(Color(0x88FFFFFF)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        a.status.rotulo.uppercase(),
                        color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold,
                        modifier = Modifier
                            .background(Color(0xCC14232B), RoundedCornerShape(8.dp))
                            .padding(horizontal = 12.dp, vertical = 6.dp)
                    )
                }
            }
            val cor = when (a.modalidade) {
                Modalidade.VENDA -> Acai
                Modalidade.TROCA -> Castanha
                Modalidade.DOACAO -> VerdeFloresta
            }
            Text(
                a.modalidade.rotulo, color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(8.dp)
                    .background(cor, RoundedCornerShape(10.dp))
                    .padding(horizontal = 10.dp, vertical = 4.dp)
            )
        }
        Column(Modifier.padding(horizontal = 12.dp, vertical = 10.dp)) {
            Text(
                textoPreco(a), fontSize = 17.sp, fontWeight = FontWeight.ExtraBold,
                color = if (a.modalidade == Modalidade.DOACAO) VerdeFloresta else RioNegro
            )
            Text(
                a.titulo, fontSize = 14.sp, minLines = 2, maxLines = 2,
                overflow = TextOverflow.Ellipsis, modifier = Modifier.padding(top = 2.dp)
            )
            Text(
                "${a.bairro} · Manaus", fontSize = 12.sp, color = Cinza, maxLines = 1,
                modifier = Modifier.padding(top = 4.dp)
            )
        }
    }
}
// ======================= PERFIL (Ativos / Finalizados / Excluídos) =======================
@Composable
fun Perfil(onAbrir: (Int) -> Unit, onSair: () -> Unit) {
    val u = Repo.logado ?: return
    var whats by remember { mutableStateOf(u.whatsapp) }
    var aba by remember { mutableIntStateOf(0) }
    var salvo by remember { mutableStateOf(false) }
    val titulos = listOf("Ativos", "Finalizados", "Excluídos")
    val status = listOf(StatusAnuncio.ATIVO, StatusAnuncio.FINALIZADO, StatusAnuncio.EXCLUIDO)[aba]
    val meus = Repo.anuncios.filter { it.donoEmail == u.email && it.status == status }

    Column(Modifier.fillMaxSize()) {
        Cabecalho()
        LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            item {
                Text(u.nome, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                Text(u.email, color = Cinza, fontSize = 13.sp)
                Spacer(Modifier.height(8.dp))
                Campo("WhatsApp (opcional)", whats, { whats = it; salvo = false }, teclado = KeyboardType.Phone)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Button(onClick = { Repo.salvarWhatsapp(whats); salvo = true }) { Text("Salvar WhatsApp") }
                    if (salvo) Text("  Salvo!", color = VerdeFloresta)
                    Spacer(Modifier.weight(1f))
                    TextButton(onClick = onSair) { Text("Sair") }
                }
                Text("Meus anúncios", fontSize = 18.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 8.dp))
            }
            item {
                TabRow(selectedTabIndex = aba, containerColor = Color.White) {
                    titulos.forEachIndexed { i, t -> Tab(selected = aba == i, onClick = { aba = i }, text = { Text(t) }) }
                }
            }
            if (meus.isEmpty()) {
                item {
                    Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                        VazioComMascote("Nenhum anúncio nesta aba")
                    }
                }
            }
            items(meus, key = { it.id }) { a -> ItemMeuAnuncio(a, onAbrir) }
        }
    }
}

@Composable
fun ItemMeuAnuncio(a: Anuncio, onAbrir: (Int) -> Unit) {
    Card(colors = CardDefaults.cardColors(containerColor = Color.White)) {
        Row(Modifier.clickable { onAbrir(a.id) }.padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
            Foto(a.imagens.firstOrNull(), Modifier.size(72.dp).clip(RoundedCornerShape(10.dp)))
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(a.titulo, fontWeight = FontWeight.SemiBold, maxLines = 1)
                Text("${a.modalidade.rotulo} · ${textoPreco(a)}", fontSize = 12.sp, color = Cinza)
                Spacer(Modifier.height(4.dp))
                SeloStatus(a.status)
            }
        }
        Row(Modifier.padding(horizontal = 6.dp)) {
            when (a.status) {
                StatusAnuncio.ATIVO -> {
                    TextButton(onClick = { Repo.mudarStatus(a.id, StatusAnuncio.FINALIZADO) }) { Text("Finalizar") }
                    TextButton(onClick = { Repo.mudarStatus(a.id, StatusAnuncio.EXCLUIDO) }) { Text("Excluir") }
                }
                StatusAnuncio.FINALIZADO ->
                    TextButton(onClick = { Repo.mudarStatus(a.id, StatusAnuncio.EXCLUIDO) }) { Text("Excluir") }
                StatusAnuncio.EXCLUIDO ->
                    TextButton(onClick = { Repo.mudarStatus(a.id, StatusAnuncio.ATIVO) }) { Text("Restaurar") }
            }
        }
    }
}

// ======================= DETALHES + CONTATO WHATSAPP =======================
fun mensagemInicial(a: Anuncio) = when (a.modalidade) {
    Modalidade.VENDA -> "Olá! Vi seu anúncio de ${a.titulo} no TrocaÊ e gostaria de saber se ainda está disponível."
    Modalidade.TROCA -> "Olá! Vi seu anúncio de ${a.titulo} no TrocaÊ e tenho interesse em fazer uma troca."
    Modalidade.DOACAO -> "Olá! Vi sua doação de ${a.titulo} no TrocaÊ e tenho interesse em receber."
}

fun abrirWhatsApp(ctx: Context, numero: String, texto: String) {
    val d = numero.filter { it.isDigit() }
    val n = if (d.startsWith("55")) d else "55$d"
    val i = Intent(Intent.ACTION_VIEW, Uri.parse("https://wa.me/$n?text=${Uri.encode(texto)}"))
    try { ctx.startActivity(i) } catch (_: Exception) { }
}

@Composable
fun TelaDetalhes(id: Int, onVoltar: () -> Unit) {
    val a = Repo.anuncios.firstOrNull { it.id == id }
    if (a == null) { Text("Anúncio não encontrado"); return }
    val ctx = LocalContext.current
    val eu = Repo.logado
    val dono = Repo.dono(a)
    val ehDono = eu?.email == a.donoEmail
    var dialogo by remember { mutableStateOf(false) }
    var msg by remember { mutableStateOf(mensagemInicial(a)) }
    var aviso by remember { mutableStateOf<String?>(null) }
    val pager = rememberPagerState(pageCount = { a.imagens.size })
    val cor = when (a.modalidade) {
        Modalidade.VENDA -> Acai
        Modalidade.TROCA -> Castanha
        Modalidade.DOACAO -> VerdeFloresta
    }

    Column(Modifier.fillMaxSize().background(AreiaRio)) {
        Column(Modifier.weight(1f).verticalScroll(rememberScrollState())) {
            Box {
                HorizontalPager(state = pager, modifier = Modifier.fillMaxWidth().height(320.dp)) { p ->
                    Foto(a.imagens[p], Modifier.fillMaxSize())
                }
                Box(
                    Modifier.statusBarsPadding().padding(12.dp).size(40.dp)
                        .clip(CircleShape).background(Color(0xDDFFFFFF)).clickable { onVoltar() },
                    contentAlignment = Alignment.Center
                ) { Text("←", fontSize = 20.sp, fontWeight = FontWeight.Bold) }
                if (a.imagens.size > 1) {
                    Text(
                        "${pager.currentPage + 1}/${a.imagens.size}",
                        color = Color.White, fontSize = 12.sp,
                        modifier = Modifier.align(Alignment.BottomEnd).padding(34.dp, 16.dp)
                            .background(Color(0x99000000), RoundedCornerShape(12.dp))
                            .padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }
            Column(
                Modifier.offset(y = (-20).dp)
                    .clip(RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp))
                    .background(AreiaRio).padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        a.modalidade.rotulo, color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold,
                        modifier = Modifier.background(cor, RoundedCornerShape(10.dp))
                            .padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                    SeloStatus(a.status)
                }
                Text(
                    textoPreco(a), fontSize = 28.sp, fontWeight = FontWeight.ExtraBold,
                    color = if (a.modalidade == Modalidade.DOACAO) VerdeFloresta else RioNegro
                )
                Text(a.titulo, fontSize = 22.sp, fontWeight = FontWeight.Bold)
                Text("${a.bairro} · Manaus", color = Cinza, fontSize = 14.sp)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    @Composable
                    fun InfoChip(texto: String) {
                        Text(
                            texto, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = RioNegro,
                            modifier = Modifier
                                .background(Color(0xFFE6EDE8), RoundedCornerShape(10.dp))
                                .padding(horizontal = 10.dp, vertical = 5.dp)
                        )
                    }
                }
                if (a.modalidade == Modalidade.TROCA && !a.desejaReceber.isNullOrBlank()) {
                    Column(
                        Modifier.fillMaxWidth().background(Color(0xFFFBF1E3), RoundedCornerShape(14.dp)).padding(14.dp)
                    ) {
                        Text("Deseja receber", fontSize = 12.sp, color = Castanha, fontWeight = FontWeight.Bold)
                        Text(a.desejaReceber, fontSize = 15.sp)
                    }
                }
                Text("Descrição", fontSize = 16.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 4.dp))
                Text(a.descricao, fontSize = 15.sp, color = Color(0xFF33423A))
                Row(
                    Modifier.fillMaxWidth().background(Color.White, RoundedCornerShape(16.dp)).padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        Modifier.size(44.dp).clip(CircleShape).background(VerdeFloresta),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            (dono?.nome?.firstOrNull() ?: '?').uppercase(),
                            color = Color.White, fontWeight = FontWeight.Bold, fontSize = 18.sp
                        )
                    }
                    Spacer(Modifier.width(12.dp))
                    Column {
                        Text(dono?.nome ?: "—", fontWeight = FontWeight.SemiBold)
                        Text("Anunciante no TrocaÊ", fontSize = 12.sp, color = Cinza)
                    }
                }
            }
        }
        Surface(shadowElevation = 12.dp, color = Color.White) {
            Column(Modifier.navigationBarsPadding().padding(16.dp)) {
                aviso?.let {
                    Text(it, color = Color(0xFF9B1C1C), fontSize = 13.sp, modifier = Modifier.padding(bottom = 8.dp))
                }
                Button(
                    enabled = a.status == StatusAnuncio.ATIVO && !ehDono,
                    onClick = {
                        if (dono?.whatsapp.isNullOrBlank()) aviso = "O anunciante ainda não cadastrou WhatsApp."
                        else { aviso = null; msg = mensagemInicial(a); dialogo = true }
                    },
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth().height(52.dp)
                ) {
                    Text(
                        when {
                            ehDono -> "Este é o seu anúncio"
                            a.status != StatusAnuncio.ATIVO -> "Anúncio indisponível"
                            a.modalidade == Modalidade.DOACAO -> "Tenho interesse"
                            else -> "Entrar em contato pelo WhatsApp"
                        },
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }

    if (dialogo) {
        AlertDialog(
            onDismissRequest = { dialogo = false },
            title = { Text("Revise sua mensagem") },
            text = { OutlinedTextField(value = msg, onValueChange = { msg = it }, minLines = 3) },
            confirmButton = {
                Button(onClick = {
                    dialogo = false
                    dono?.let { abrirWhatsApp(ctx, it.whatsapp, msg) }
                }) { Text("Abrir WhatsApp") }
            },
            dismissButton = { TextButton(onClick = { dialogo = false }) { Text("Cancelar") } }
        )
    }
}

// ======================= PUBLICAR ANÚNCIO (com fotos) =======================
@Composable
fun TelaPublicar(onVoltar: () -> Unit, onPublicado: () -> Unit) {
    val cats = categorias.drop(1)
    var titulo by remember { mutableStateOf("") }
    var descricao by remember { mutableStateOf("") }
    var categoria by remember { mutableStateOf(cats.first()) }
    var condicao by remember { mutableStateOf("Usado") }
    var modalidade by remember { mutableStateOf(Modalidade.VENDA) }
    var preco by remember { mutableStateOf("") }
    var desejaReceber by remember { mutableStateOf("") }
    var bairro by remember { mutableStateOf("") }
    var fotos by remember { mutableStateOf<List<String>>(emptyList()) }
    var erro by remember { mutableStateOf<String?>(null) }

    val seletor = rememberLauncherForActivityResult(ActivityResultContracts.PickMultipleVisualMedia(5)) { uris ->
        fotos = uris.map { it.toString() }.take(5)
    }

    Column(Modifier.fillMaxSize().background(AreiaRio)) {
        Box(Modifier.fillMaxWidth().background(VerdeFloresta).statusBarsPadding().padding(12.dp)) {
            Text("← Publicar anúncio", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 18.sp,
                modifier = Modifier.clickable { onVoltar() }.padding(4.dp))
        }
        Column(
            Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text("Fotos (1 a 5)", fontWeight = FontWeight.Bold)
            OutlinedButton(onClick = {
                seletor.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
            }) { Text(if (fotos.isEmpty()) "Escolher fotos da galeria" else "Trocar fotos (${fotos.size})") }
            if (fotos.isNotEmpty()) {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(fotos) { Foto(it, Modifier.size(90.dp).clip(RoundedCornerShape(10.dp))) }
                }
            }
            Campo("Título", titulo, { titulo = it })
            Campo("Descrição", descricao, { descricao = it }, linhas = 3)
            Text("Modalidade", fontWeight = FontWeight.Bold)
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(Modalidade.values().toList()) { m -> Chip(m.rotulo, modalidade == m) { modalidade = m } }
            }
            when (modalidade) {
                Modalidade.VENDA -> Campo("Preço (R$)", preco, { preco = it }, teclado = KeyboardType.Decimal)
                Modalidade.TROCA -> Campo("O que deseja receber?", desejaReceber, { desejaReceber = it })
                Modalidade.DOACAO -> Text("Doação não tem preço.", color = Cinza)
            }
            Text("Categoria", fontWeight = FontWeight.Bold)
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(cats) { c -> Chip(c, categoria == c) { categoria = c } }
            }
            Text("Condição", fontWeight = FontWeight.Bold)
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(condicoes) { c -> Chip(c, condicao == c) { condicao = c } }
            }
            Campo("Bairro", bairro, { bairro = it })
            erro?.let { Text(it, color = Color(0xFF9B1C1C)) }
            Button(
                onClick = {
                    val valor = preco.replace(",", ".").toDoubleOrNull()
                    erro = when {
                        fotos.isEmpty() -> "Adicione ao menos 1 foto."
                        titulo.trim().length < 3 -> "Informe um título (mín. 3 letras)."
                        descricao.trim().length < 10 -> "A descrição precisa de ao menos 10 caracteres."
                        bairro.trim().length < 2 -> "Informe o bairro."
                        modalidade == Modalidade.VENDA && (valor == null || valor <= 0) ->
                            "Informe um preço maior que zero para venda."
                        modalidade == Modalidade.TROCA && desejaReceber.isBlank() ->
                            "Diga o que deseja receber na troca."
                        else -> null
                    }
                    if (erro == null) {
                        Repo.publicar(
                            Anuncio(
                                id = 0, titulo = titulo.trim(), descricao = descricao.trim(),
                                categoria = categoria, condicao = condicao, modalidade = modalidade,
                                preco = if (modalidade == Modalidade.VENDA)
                                    "R$ " + String.format(Locale.forLanguageTag("pt-BR"), "%.2f", valor) else null,
                                desejaReceber = if (modalidade == Modalidade.TROCA) desejaReceber.trim() else null,
                                bairro = bairro.trim(), imagens = fotos,
                                status = StatusAnuncio.ATIVO, donoEmail = Repo.logado?.email ?: ""
                            )
                        )
                        onPublicado()
                    }
                },
                modifier = Modifier.fillMaxWidth().height(50.dp)
            ) { Text("Publicar anúncio") }
            Spacer(Modifier.navigationBarsPadding())
        }
    }
}