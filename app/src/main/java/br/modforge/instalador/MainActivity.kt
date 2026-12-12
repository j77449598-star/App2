package br.modforge.instalador

import android.app.Activity
import android.content.Intent
import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.net.Uri
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import androidx.documentfile.provider.DocumentFile

class MainActivity : Activity() {
    private lateinit var status: TextView
    private lateinit var tutorial: View
    private val prefs by lazy { getSharedPreferences("config", MODE_PRIVATE) }
    private val site = "https://modforge-among-us.netlify.app/mods.html"
    private val dp by lazy { resources.displayMetrics.density }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val tela = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        tela.addView(LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = android.view.Gravity.BOTTOM
            setPadding((20 * dp).toInt(), (48 * dp).toInt(), (20 * dp).toInt(), (20 * dp).toInt())
            background = GradientDrawable(GradientDrawable.Orientation.TL_BR, intArrayOf(Color.parseColor("#39347A"), Color.parseColor("#141233")))
            addView(texto("Instalador de Mods", 30f, "#FFFFFF", true))
            addView(texto("Among Us", 30f, "#8FE3F0", true))
        })
        val corpo = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding((20 * dp).toInt(), (16 * dp).toInt(), (20 * dp).toInt(), (24 * dp).toInt()) }
                corpo.addView(texto("App não oficial. Não modifica o jogo.", 14f, "#8FE3F0", false))
        status = texto("", 15f, "#ECEAFF", false).apply { setPadding(0, (14 * dp).toInt(), 0, (6 * dp).toInt()) }
        corpo.addView(status)
        corpo.addView(botao("0. Baixar o Fusion Core", "#2A8FA0") { startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://github.com/All-Of-Us-Mods/FusionCore/releases/latest"))) })
        corpo.addView(botao("1. Escolher a pasta de mods", "#39347A") { startActivityForResult(Intent(Intent.ACTION_OPEN_DOCUMENT_TREE), 1) })
        corpo.addView(botao("2. Instalar uma DLL", "#FF5A6E") {
            startActivityForResult(Intent(Intent.ACTION_OPEN_DOCUMENT).apply { addCategory(Intent.CATEGORY_OPENABLE); type = "*/*" }, 2)
        })
        corpo.addView(botao("Ver mods instalados", "#39347A") { listar() })
        corpo.addView(botao("Abrir meu site de mods", "#2A8FA0") { startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(site))) })
        corpo.addView(botao("Como usar", "#39347A") { tutorial.visibility = if (tutorial.visibility == View.VISIBLE) View.GONE else View.VISIBLE })
        tutorial = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            visibility = View.GONE
            setPadding((16 * dp).toInt(), (8 * dp).toInt(), (16 * dp).toInt(), (16 * dp).toInt())
            background = fundo("#1F1C4A")
            addView(passo("Passo 1", "0. Baixar o Fusion Core", "#2A8FA0", "Na página que abrir, toque em Assets, baixe o arquivo que termina em .apk, instale e abra o Among Us uma vez por ele."))
            addView(passo("Passo 2", "1. Escolher a pasta de mods", "#39347A", "Selecione a pasta de plugins do Fusion Core."))
            addView(passo("Passo 3", "Abrir meu site de mods", "#2A8FA0", "No site, baixe a DLL do mod que você quer."))
            addView(passo("Passo 4", "2. Instalar uma DLL", "#FF5A6E", "Escolha a DLL baixada. Também dá para compartilhar a DLL com este app."))
            addView(passo("Passo 5", "Ver mods instalados", "#39347A", "Confira se a DLL aparece na lista."))
            addView(texto("Por fim, abra o jogo pelo Fusion Core. No Android 11 ou mais novo, a pasta Android/data pode estar bloqueada.\n\nArte do ícone: Vecteezy.", 13f, "#ECEAFF", false).apply { setPadding(0, (14 * dp).toInt(), 0, 0) })
        }
        corpo.addView(tutorial)
        tela.addView(corpo)
        setContentView(ScrollView(this).apply { setBackgroundColor(Color.parseColor("#141233")); addView(tela) })
        atualizar()
        if (intent?.action == Intent.ACTION_SEND) {
            @Suppress("DEPRECATION")
            (intent.getParcelableExtra<Uri>(Intent.EXTRA_STREAM))?.let { instalar(it) }
        }
    }

    private fun passo(titulo: String, botaoTexto: String, cor: String, explicacao: String) = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        setPadding(0, (14 * dp).toInt(), 0, 0)
        addView(texto(titulo, 14f, "#8FE3F0", true))
        addView(TextView(context).apply {
            text = botaoTexto; textSize = 15f; setTextColor(Color.WHITE); gravity = android.view.Gravity.CENTER
            background = fundo(cor)
            layoutParams = LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, (44 * dp).toInt()).apply { topMargin = (6 * dp).toInt() }
        })
        addView(texto(explicacao, 14f, "#ECEAFF", false).apply { setPadding(0, (6 * dp).toInt(), 0, 0) })
    }

    private fun fundo(cor: String) = GradientDrawable().apply { setColor(Color.parseColor(cor)); cornerRadius = 16 * dp }

    private fun texto(t: String, tamanho: Float, cor: String, negrito: Boolean) = TextView(this).apply {
        text = t; textSize = tamanho; setTextColor(Color.parseColor(cor))
        if (negrito) setTypeface(typeface, android.graphics.Typeface.BOLD)
    }

    private fun botao(t: String, cor: String, acao: () -> Unit) = Button(this).apply {
        text = t; setTextColor(Color.WHITE); isAllCaps = false; textSize = 16f
        background = fundo(cor)
        layoutParams = LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, (54 * dp).toInt()).apply { topMargin = (10 * dp).toInt() }
        setOnClickListener { acao() }
    }

    private fun pasta(): DocumentFile? = prefs.getString("pasta", null)?.let { DocumentFile.fromTreeUri(this, Uri.parse(it)) }

    private fun atualizar() { status.text = if (pasta() == null) "Escolha primeiro a pasta de plugins do seu carregador de mods." else "Pasta: ${pasta()?.name}" }

    private fun listar() {
        val nomes = pasta()?.listFiles()?.mapNotNull { it.name }?.filter { it.endsWith(".dll") }
        status.text = if (nomes.isNullOrEmpty()) "Nenhum mod nessa pasta." else nomes.joinToString("\n")
    }

    private fun instalar(uri: Uri) {
        val destino = pasta() ?: return run { status.text = "Escolha a pasta primeiro." }
        val nome = (DocumentFile.fromSingleUri(this, uri)?.name ?: "mod.dll").replace(Regex("[^A-Za-z0-9_.\\-]"), "_")
        if (!nome.endsWith(".dll", ignoreCase = true)) return run { status.text = "Só arquivos .dll." }
        try {
            destino.findFile(nome)?.delete()
            val novo = destino.createFile("application/octet-stream", nome.removeSuffix(".dll"))
                ?: return run { status.text = "Não foi possível criar o arquivo." }
            contentResolver.openInputStream(uri)!!.use { entrada -> contentResolver.openOutputStream(novo.uri)!!.use { entrada.copyTo(it) } }
            status.text = "Instalado: ${novo.name}. Abra o jogo pelo carregador."
        } catch (e: Exception) { status.text = "Erro: ${e.message}" }
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        val uri = data?.data
        if (resultCode != RESULT_OK || uri == null) return
        if (requestCode == 1) {
            contentResolver.takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_GRANT_WRITE_URI_PERMISSION)
            prefs.edit().putString("pasta", uri.toString()).apply()
            atualizar()
        } else instalar(uri)
    }
}
