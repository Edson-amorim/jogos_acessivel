package com.edson.dominoacessivel

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val MAPA_IMAGENS_CARTAS_YUGIOH: Map<Int, Int> = mapOf(
    1 to R.drawable.carta_1, 2 to R.drawable.carta_2, 3 to R.drawable.carta_3, 4 to R.drawable.carta_4,
    5 to R.drawable.carta_5, 6 to R.drawable.carta_6, 7 to R.drawable.carta_7, 8 to R.drawable.carta_8,
    9 to R.drawable.carta_9, 10 to R.drawable.carta_10, 11 to R.drawable.carta_11, 12 to R.drawable.carta_12,
    13 to R.drawable.carta_13, 14 to R.drawable.carta_14, 15 to R.drawable.carta_15, 16 to R.drawable.carta_16,
    17 to R.drawable.carta_17, 18 to R.drawable.carta_18, 19 to R.drawable.carta_19, 20 to R.drawable.carta_20,
    21 to R.drawable.carta_21, 22 to R.drawable.carta_22, 23 to R.drawable.carta_23, 24 to R.drawable.carta_24,
    25 to R.drawable.carta_25, 26 to R.drawable.carta_26, 27 to R.drawable.carta_27, 28 to R.drawable.carta_28,
    29 to R.drawable.carta_29, 30 to R.drawable.carta_30, 31 to R.drawable.carta_31, 32 to R.drawable.carta_32,
    33 to R.drawable.carta_33, 34 to R.drawable.carta_34, 35 to R.drawable.carta_35, 36 to R.drawable.carta_36,
    37 to R.drawable.carta_37, 38 to R.drawable.carta_38, 39 to R.drawable.carta_39, 40 to R.drawable.carta_40,
    41 to R.drawable.carta_41, 42 to R.drawable.carta_42, 43 to R.drawable.carta_43, 44 to R.drawable.carta_44,
    45 to R.drawable.carta_45, 46 to R.drawable.carta_46, 47 to R.drawable.carta_47, 48 to R.drawable.carta_48,
    49 to R.drawable.carta_49, 50 to R.drawable.carta_50, 51 to R.drawable.carta_51, 52 to R.drawable.carta_52,
    53 to R.drawable.carta_53, 54 to R.drawable.carta_54, 55 to R.drawable.carta_55, 56 to R.drawable.carta_56,
    57 to R.drawable.carta_57, 58 to R.drawable.carta_58, 59 to R.drawable.carta_59, 60 to R.drawable.carta_60,
    61 to R.drawable.carta_61, 62 to R.drawable.carta_62, 63 to R.drawable.carta_63, 64 to R.drawable.carta_64,
    65 to R.drawable.carta_24, 66 to R.drawable.carta_8, 67 to R.drawable.carta_22, 68 to R.drawable.carta_17, 69 to R.drawable.carta_30,
    70 to R.drawable.carta_39, 71 to R.drawable.carta_39, 72 to R.drawable.carta_39, 73 to R.drawable.carta_39, 74 to R.drawable.carta_39,
    75 to R.drawable.carta_1, 76 to R.drawable.carta_14, 77 to R.drawable.carta_8, 78 to R.drawable.carta_10,
    79 to R.drawable.carta_17, 80 to R.drawable.carta_18, 81 to R.drawable.carta_32, 82 to R.drawable.carta_32,
    83 to R.drawable.carta_55, 84 to R.drawable.carta_5, 85 to R.drawable.carta_24,
    86 to R.drawable.carta_11, 87 to R.drawable.carta_8, 88 to R.drawable.carta_13, 89 to R.drawable.carta_3,
    90 to R.drawable.carta_3, 91 to R.drawable.carta_23, 92 to R.drawable.carta_44, 93 to R.drawable.carta_14,
    94 to R.drawable.carta_21, 95 to R.drawable.carta_1, 96 to R.drawable.carta_13, 97 to R.drawable.carta_8,
    98 to R.drawable.carta_13, 99 to R.drawable.carta_9, 100 to R.drawable.carta_8, 101 to R.drawable.carta_15,
    102 to R.drawable.carta_8, 103 to R.drawable.carta_15, 104 to R.drawable.carta_13, 105 to R.drawable.carta_16,
    106 to R.drawable.carta_15, 107 to R.drawable.carta_5, 108 to R.drawable.carta_6, 109 to R.drawable.carta_7,
    110 to R.drawable.carta_2, 111 to R.drawable.carta_11, 112 to R.drawable.carta_9, 113 to R.drawable.carta_54,
    114 to R.drawable.carta_19, 115 to R.drawable.carta_11, 116 to R.drawable.carta_13, 117 to R.drawable.carta_17,
    118 to R.drawable.carta_1, 119 to R.drawable.carta_10, 120 to R.drawable.carta_8, 121 to R.drawable.carta_1,
    122 to R.drawable.carta_13, 123 to R.drawable.carta_6, 124 to R.drawable.carta_1, 125 to R.drawable.carta_2,
    126 to R.drawable.carta_6, 127 to R.drawable.carta_13, 128 to R.drawable.carta_7, 129 to R.drawable.carta_8,
    130 to R.drawable.carta_15, 131 to R.drawable.carta_1, 132 to R.drawable.carta_13, 133 to R.drawable.carta_11,
    134 to R.drawable.carta_8, 135 to R.drawable.carta_3, 136 to R.drawable.carta_8, 137 to R.drawable.carta_13,
    138 to R.drawable.carta_11, 139 to R.drawable.carta_19, 140 to R.drawable.carta_17,
    141 to R.drawable.carta_25, 142 to R.drawable.carta_25, 143 to R.drawable.carta_24, 144 to R.drawable.carta_25,
    145 to R.drawable.carta_26, 146 to R.drawable.carta_23, 147 to R.drawable.carta_23, 148 to R.drawable.carta_39,
    149 to R.drawable.carta_57, 150 to R.drawable.carta_25, 151 to R.drawable.carta_21, 152 to R.drawable.carta_23,
    153 to R.drawable.carta_28, 154 to R.drawable.carta_29, 155 to R.drawable.carta_30, 156 to R.drawable.carta_23,
    157 to R.drawable.carta_28, 158 to R.drawable.carta_29, 159 to R.drawable.carta_30,
    160 to R.drawable.carta_55, 161 to R.drawable.carta_56, 162 to R.drawable.carta_55, 163 to R.drawable.carta_54,
    164 to R.drawable.carta_54, 165 to R.drawable.carta_54, 166 to R.drawable.carta_5, 167 to R.drawable.carta_19,
    168 to R.drawable.carta_7, 169 to R.drawable.carta_7, 170 to R.drawable.carta_7, 171 to R.drawable.carta_7,
    172 to R.drawable.carta_3, 173 to R.drawable.carta_1, 174 to R.drawable.carta_2, 175 to R.drawable.carta_11,
    176 to R.drawable.carta_3, 177 to R.drawable.carta_13, 178 to R.drawable.carta_13, 179 to R.drawable.carta_44,
    180 to R.drawable.carta_13, 181 to R.drawable.carta_44, 182 to R.drawable.carta_8, 183 to R.drawable.carta_8,
    184 to R.drawable.carta_8, 185 to R.drawable.carta_51, 186 to R.drawable.carta_52, 187 to R.drawable.carta_37,
    188 to R.drawable.carta_23, 189 to R.drawable.carta_37, 190 to R.drawable.carta_35, 191 to R.drawable.carta_60,
    192 to R.drawable.carta_60, 193 to R.drawable.carta_13, 194 to R.drawable.carta_8, 195 to R.drawable.carta_13,
    196 to R.drawable.carta_37, 197 to R.drawable.carta_12, 198 to R.drawable.carta_13, 199 to R.drawable.carta_6,
    200 to R.drawable.carta_6, 201 to R.drawable.carta_35, 202 to R.drawable.carta_1, 203 to R.drawable.carta_8,
    204 to R.drawable.carta_13, 205 to R.drawable.carta_8, 206 to R.drawable.carta_19, 207 to R.drawable.carta_13,
    208 to R.drawable.carta_19, 209 to R.drawable.carta_13, 210 to R.drawable.carta_8, 211 to R.drawable.carta_11,
    212 to R.drawable.carta_8, 213 to R.drawable.carta_17, 214 to R.drawable.carta_13, 215 to R.drawable.carta_6,
    216 to R.drawable.carta_22, 217 to R.drawable.carta_21, 218 to R.drawable.carta_24, 219 to R.drawable.carta_24,
    220 to R.drawable.carta_23, 221 to R.drawable.carta_24, 222 to R.drawable.carta_24, 223 to R.drawable.carta_23,
    224 to R.drawable.carta_1, 225 to R.drawable.carta_22, 226 to R.drawable.carta_1, 227 to R.drawable.carta_14,
    228 to R.drawable.carta_25, 229 to R.drawable.carta_57, 230 to R.drawable.carta_57, 231 to R.drawable.carta_28,
    232 to R.drawable.carta_28, 233 to R.drawable.carta_28, 234 to R.drawable.carta_28, 235 to R.drawable.carta_30,
    236 to R.drawable.carta_29, 237 to R.drawable.carta_1, 238 to R.drawable.carta_29, 239 to R.drawable.carta_29,
    240 to R.drawable.carta_31
)

/**
 * Mapeamento direto de recursos drawable (substitui Resources.getIdentifier,
 * desencorajado pelo Android Lint e inseguro com isShrinkResources = true).
 */
fun obterIdRecursoCarta(idCarta: Int): Int {
    MAPA_IMAGENS_CARTAS_YUGIOH[idCarta]?.let { return it }
    val carta = CatalogoYugiohLuna.todasAsCartas.firstOrNull { it.id == idCarta } ?: return R.drawable.carta_1
    return when (carta.tipo) {
        TipoCartaYugioh.MAGIA -> when (carta.subtipoBackrow) {
            SubtipoMagiaArmadilhaYugioh.CAMPO -> R.drawable.carta_57
            SubtipoMagiaArmadilhaYugioh.EQUIPAMENTO -> R.drawable.carta_25
            SubtipoMagiaArmadilhaYugioh.RITUAL -> R.drawable.carta_23
            else -> R.drawable.carta_24
        }
        TipoCartaYugioh.ARMADILHA -> when (carta.subtipoBackrow) {
            SubtipoMagiaArmadilhaYugioh.CONTINUA -> R.drawable.carta_31
            SubtipoMagiaArmadilhaYugioh.RESPOSTA -> R.drawable.carta_29
            else -> R.drawable.carta_28
        }
        TipoCartaYugioh.MONSTRO -> when (carta.tipoMonstro) {
            TipoMonstroYugioh.DRAGAO -> R.drawable.carta_13
            TipoMonstroYugioh.MAGO -> R.drawable.carta_1
            TipoMonstroYugioh.GUERREIRO -> R.drawable.carta_3
            TipoMonstroYugioh.DEMONIO -> R.drawable.carta_37
            TipoMonstroYugioh.MAQUINA -> R.drawable.carta_51
            TipoMonstroYugioh.BESTA_ALADA -> R.drawable.carta_17
            TipoMonstroYugioh.ROCHA -> R.drawable.carta_7
            TipoMonstroYugioh.BESTA_DIVINA -> R.drawable.carta_42
            else -> R.drawable.carta_15
        }
    }
}

@Composable
fun CardMonstroVisual(
    carta: CartaYugioh,
    emCampo: Boolean = false,
    emAtaque: Boolean = true,
    oculto: Boolean = false,
    visivelParaJogador: Boolean = true,
    atkExibido: Int = carta.atk,
    defExibido: Int = carta.def,
    modifier: Modifier = Modifier
) {
    val esconderInformacoes = oculto && !visivelParaJogador
    val corBorda = when {
        esconderInformacoes -> Color(0xFF94A3B8)
        carta.tipo == TipoCartaYugioh.MONSTRO -> if (carta.nivel >= 10) Color(0xFFFFD700) else Color(0xFFF59E0B)
        carta.tipo == TipoCartaYugioh.MAGIA -> Color(0xFF10B981)
        else -> Color(0xFFA855F7)
    }
    val corFundo = when {
        esconderInformacoes -> Color(0xFF1E1B4B)
        carta.tipo == TipoCartaYugioh.MONSTRO -> Color(0xFF1E293B)
        carta.tipo == TipoCartaYugioh.MAGIA -> Color(0xFF064E3B)
        else -> Color(0xFF4A044E)
    }

    val descricaoCard = if (esconderInformacoes) {
        "Monstro oculto virado para baixo em Posição de Defesa"
    } else if (carta.tipo == TipoCartaYugioh.MONSTRO) {
        val pos = if (emAtaque) "em Posição de Ataque" else if (oculto) "oculto em Posição de Defesa" else "em Posição de Defesa"
        "${carta.nome}, $pos, Ataque $atkExibido, Defesa $defExibido"
    } else {
        carta.nome
    }

    Card(
        colors = CardDefaults.cardColors(containerColor = corFundo),
        shape = RoundedCornerShape(10.dp),
        modifier = modifier
            .border(2.dp, corBorda, RoundedCornerShape(10.dp))
            .padding(2.dp)
            .semantics(mergeDescendants = true) {
                contentDescription = descricaoCard
            }
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .padding(4.dp)
                .clearAndSetSemantics {}
        ) {
            if (esconderInformacoes) {
                Column(
                    modifier = Modifier
                        .size(if (emCampo) 115.dp else 56.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(Color(0xFF312E81))
                        .border(1.5.dp, Color(0xFF94A3B8), RoundedCornerShape(8.dp)),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = "CARTA\nOCULTA",
                        color = Color(0xFFE2E8F0),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.ExtraBold,
                        textAlign = TextAlign.Center
                    )
                }
                Spacer(modifier = Modifier.height(3.dp))
                Text(
                    text = "Defesa Oculta",
                    color = Color(0xFFCBD5E1),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1
                )
            } else {
                Image(
                    painter = painterResource(id = obterIdRecursoCarta(carta.id)),
                    contentDescription = null,
                    modifier = Modifier
                        .size(if (emCampo) 115.dp else 56.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .border(1.5.dp, Color(0xFFFFD54F), RoundedCornerShape(8.dp)),
                    contentScale = ContentScale.Crop
                )
                Spacer(modifier = Modifier.height(3.dp))
                Text(
                    text = carta.nome,
                    color = Color.White,
                    fontSize = if (emCampo) 12.sp else 10.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1
                )
                if (carta.tipo == TipoCartaYugioh.MONSTRO) {
                    Text(
                        text = "★".repeat(carta.nivel.coerceIn(1, 10)),
                        color = Color(0xFFFFD54F),
                        fontSize = 9.sp
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(text = "⚔️$atkExibido", color = Color(0xFFFCA5A5), fontSize = 11.sp, fontWeight = FontWeight.ExtraBold)
                        Text(text = "🛡️$defExibido", color = Color(0xFF93C5FD), fontSize = 11.sp, fontWeight = FontWeight.ExtraBold)
                    }
                }
            }
        }
    }
}

