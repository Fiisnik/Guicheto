// Données inventées et dessins partagés par les trois maquettes.
const DESSINS = {
  cheesecake: `
    <path d="M18 122 L184 116 L184 124 L18 130Z" fill="#0002"/>
    <path d="M20 74 L180 66 V104 L20 110Z" fill="#fff3d0"/>
    <path d="M100 70 L180 66 V104 L100 107Z" fill="#f3dfae"/>
    <path d="M20 108 L180 102 V118 L20 124Z" fill="#b9753a"/>
    <path d="M100 105 L180 102 V118 L100 121Z" fill="#9a5c2a"/>
    <path d="M20 74 L148 34 Q174 42 180 66Z" fill="#ffd23f"/>
    <path d="M20 74 L180 66 V74 Q172 86 163 75 Q154 70 146 80 Q137 92 128 78 Q116 72 104 82 Q94 90 86 79 Q70 74 56 84 Q46 90 40 79 Q30 76 20 80Z" fill="#f5b81c"/>
    <path d="M44 68 L140 40" stroke="#fff" stroke-width="4" stroke-linecap="round" opacity=".55"/>
    <ellipse cx="138" cy="50" rx="24" ry="12" fill="#fff6c9"/><ellipse cx="138" cy="49" rx="19" ry="9" fill="#ffe05c"/>
    <path d="M138 40V58M120 49H156M125 43L151 55M151 43L125 55" stroke="#fff6c9" stroke-width="2"/>`,
  eclair: `
    <ellipse cx="102" cy="118" rx="84" ry="8" fill="#0002"/>
    <rect x="16" y="56" width="168" height="58" rx="29" fill="#d9964a"/>
    <path d="M20 92 Q40 114 60 114 H142 Q172 114 181 92 Q160 104 100 104 Q40 104 20 92Z" fill="#b5702c"/>
    <path d="M18 76 Q24 46 56 46 H146 Q178 46 182 76 Q176 88 164 80 Q152 74 142 84 Q130 92 120 82 Q106 74 94 84 Q82 92 70 82 Q58 76 46 85 Q28 92 18 76Z" fill="#5a2f1b"/>
    <path d="M44 58 Q50 53 64 53 H124" stroke="#a5694a" stroke-width="5" stroke-linecap="round" fill="none"/>
    <path d="M52 70 L64 60 L78 70 L92 60 L106 70 L120 60 L134 70 L148 60" stroke="#f3dcc0" stroke-width="4" fill="none" stroke-linejoin="round" stroke-linecap="round"/>`,
  tarte: `
    <ellipse cx="100" cy="124" rx="74" ry="7" fill="#0002"/>
    <path d="M22 78 H178 L162 118 Q160 122 154 122 H46 Q40 122 38 118Z" fill="#d38b3f"/>
    <path d="M110 78 H178 L162 118 Q160 122 154 122 H110Z" fill="#b56f2a"/>
    <path d="M44 82 L52 120M66 82 L70 121M90 82 L91 121M114 82 L112 121M138 82 L132 121M160 82 L150 120" stroke="#9d5c20" stroke-width="3"/>
    <ellipse cx="100" cy="74" rx="80" ry="24" fill="#e6a452"/><ellipse cx="100" cy="72" rx="68" ry="18" fill="#c97f2d"/>
    <g fill="#fbeab0"><path d="M44 72 Q50 56 74 58 Q88 62 86 70 Q72 82 44 72Z"/><path d="M82 62 Q96 48 116 56 Q124 64 112 70 Q94 74 82 62Z"/><path d="M114 72 Q124 56 148 62 Q160 70 150 78 Q128 84 114 72Z"/><path d="M72 80 Q88 70 108 78 Q112 86 98 88 Q80 90 72 80Z"/></g>
    <g fill="none" stroke="#e2bd62" stroke-width="2.5"><path d="M52 70 Q64 64 78 66M92 61 Q104 57 114 61M122 71 Q136 66 148 70M80 81 Q92 78 102 82"/></g>
    <g fill="#fff7e0"><ellipse cx="66" cy="54" rx="7" ry="3" transform="rotate(-20 66 54)"/><ellipse cx="132" cy="53" rx="7" ry="3" transform="rotate(24 132 53)"/><ellipse cx="110" cy="83" rx="7" ry="3" transform="rotate(12 110 83)"/></g>`,
  chou: `
    <ellipse cx="100" cy="126" rx="62" ry="7" fill="#0002"/>
    <path d="M38 98 H162 Q160 126 128 126 H72 Q40 126 38 98Z" fill="#cf8b42"/><path d="M100 98 H162 Q160 126 128 126 H100Z" fill="#b26f2c"/>
    <path d="M32 92 Q34 78 50 82 Q56 72 70 80 Q80 70 92 79 Q104 70 114 79 Q126 71 136 80 Q150 73 156 83 Q170 82 168 94 Q160 106 148 100 Q136 108 124 101 Q110 109 98 101 Q84 108 72 101 Q58 108 48 100 Q34 104 32 92Z" fill="#f2d9ae"/>
    <path d="M36 78 Q38 26 100 26 Q162 26 164 78 Q132 88 100 88 Q68 88 36 78Z" fill="#dda052"/>
    <path d="M108 26 Q162 30 164 78 Q146 84 124 87 Q142 60 108 26Z" fill="#bd7a33"/>
    <path d="M56 58 Q62 40 84 36" stroke="#f3c98a" stroke-width="6" stroke-linecap="round" fill="none"/>
    <g fill="#7c4518"><path d="M92 34l10 3-4 8-9-3zM116 46l9 5-6 7-8-5zM80 54l9-2 2 9-9 2zM134 62l8 6-7 5-6-6zM102 64l9 1-1 8-9-1zM62 68l8 1-2 7-8-2z"/></g>
    <g fill="#fff"><circle cx="110" cy="38" r="2.5"/><circle cx="96" cy="54" r="2.5"/><circle cx="122" cy="68" r="2.5"/><circle cx="74" cy="46" r="2.5"/><circle cx="88" cy="72" r="2.5"/></g>`,
  falafel: bol(`<ellipse cx="100" cy="66" rx="70" ry="17" fill="#f0dcab"/><path d="M52 66 Q76 54 100 64 Q124 74 146 62" stroke="#d9bd7c" stroke-width="5" fill="none" stroke-linecap="round"/>
    <path d="M120 64 L158 18 Q174 34 166 62Z" fill="#edc07a"/><path d="M142 58 L166 30 Q172 44 166 62Z" fill="#d39f52"/>
    <g fill="#8a5423"><circle cx="58" cy="54" r="17"/><circle cx="92" cy="46" r="18"/><circle cx="118" cy="60" r="16"/></g>
    <g fill="#a96c32"><circle cx="54" cy="49" r="10"/><circle cx="87" cy="40" r="11"/><circle cx="114" cy="55" r="9"/></g>
    <g fill="#3f8f3a"><path d="M74 68q8-10 16-2q-7 8-16 2zM132 70q6-9 14-2q-6 7-14 2z"/></g>`),
  riz: bol(`<path d="M32 70 Q48 28 98 30 Q150 30 168 70Z" fill="#fff4d6"/><path d="M104 30 Q152 32 168 70 H120 Q130 48 104 30Z" fill="#eedcae"/>
    <g fill="#c57a2f"><path d="M56 52q12-20 32-12q8 12-4 20q-18 8-28-8z"/><path d="M96 44q16-14 32 0q6 16-10 20q-20 2-22-20z"/></g><g stroke="#8d4d17" stroke-width="3.5" stroke-linecap="round"><path d="M66 46l12 10M78 41l10 10M106 42l14 12M118 40l8 9"/></g>
    <circle cx="146" cy="56" r="14" fill="#ffd23f"/><circle cx="146" cy="56" r="10" fill="#fff0a0"/><path d="M146 46v20M136 56h20" stroke="#ffd23f" stroke-width="2.5"/>
    <g fill="#3f8f3a"><path d="M42 64q8-10 16-2q-7 8-16 2zM88 66q8-10 16-2q-7 8-16 2z"/></g>`),
  soupe: bol(`<ellipse cx="100" cy="67" rx="70" ry="16" fill="#e98a26"/><path d="M58 66 Q80 56 104 64 Q126 72 142 62" stroke="#fff2dc" stroke-width="5" fill="none" stroke-linecap="round"/>
    <g fill="#b85c10"><circle cx="72" cy="74" r="3.5"/><circle cx="118" cy="76" r="3.5"/><circle cx="132" cy="70" r="3"/><circle cx="92" cy="57" r="3"/></g><path d="M96 70q10-13 22-2q-10 10-22 2z" fill="#3f8f3a"/>
    <g stroke="var(--vapeur,#fff)" stroke-width="5" stroke-linecap="round" fill="none" opacity=".65"><path d="M76 42q-9-10 0-19t0-18M104 40q-9-10 0-19t0-18M130 42q-9-10 0-19"/></g>`),
  fattouche: bol(`<g fill="#5aa845"><path d="M34 68q-6-32 24-34q18 16 8 38z"/><path d="M78 66q-2-40 28-42q20 20 4 46z"/><path d="M124 66q4-34 36-26q10 18-4 32z"/></g><g fill="#3c8434"><path d="M56 70q2-26 26-24q10 14 2 26z"/><path d="M104 70q8-28 30-18q6 12-2 22z"/></g>
    <g fill="#e94f64"><circle cx="66" cy="62" r="11"/><circle cx="120" cy="50" r="11"/><circle cx="146" cy="64" r="10"/></g><g fill="#fff0f0"><circle cx="66" cy="62" r="7.5"/><circle cx="120" cy="50" r="7.5"/><circle cx="146" cy="64" r="7"/></g>
    <g fill="#edc07a"><path d="M84 40l18-8 2 18zM44 46l16 2-10 14zM132 34l16-2-4 16z"/></g>`)
};
function bol(contenu) {
  return `<ellipse cx="100" cy="134" rx="52" ry="6" fill="#0002"/><ellipse cx="100" cy="68" rx="79" ry="21" fill="var(--bol2,#d9e4e8)" stroke="var(--bol2,#d9e4e8)" stroke-width="3"/>${contenu}
    <path d="M20 68 Q24 88 100 88 Q176 88 180 68 Q178 132 122 134 H78 Q22 132 20 68Z" fill="var(--bol,#fff)"/>
    <path d="M118 88 Q176 86 180 68 Q178 132 122 134 H108 Q144 120 118 88Z" fill="var(--bol2,#d9e4e8)"/>`;
}
const dessin = (cle) => `<svg viewBox="0 0 200 146" aria-hidden="true">${DESSINS[cle]}</svg>`;
const euros = (c) => (c / 100).toFixed(2).replace('.', ',') + ' €';

const BOUTIQUES = {
  patisserie: { nom: 'Ondine', genre: 'Pâtisserie', phrase: 'Cuit ce matin, à retirer à midi.', panier: { cheesecake: 1, eclair: 2 }, produits: [
    { id: 'cheesecake', nom: 'Cheesecake citron', prix: 520, reste: 1 },
    { id: 'eclair', nom: 'Éclair café', prix: 410, reste: 14 },
    { id: 'tarte', nom: 'Tarte poire-amande', prix: 480, reste: 6 },
    { id: 'chou', nom: 'Chou praliné', prix: 360, reste: 0 }] },
  restaurant: { nom: 'Sésame', genre: 'Cantine', phrase: 'Des bols chauds, prêts à midi.', panier: { falafel: 1, soupe: 1 }, produits: [
    { id: 'falafel', nom: 'Falafels et houmous', prix: 1150, reste: 9 },
    { id: 'riz', nom: 'Riz, poulet, citron', prix: 1390, reste: 3 },
    { id: 'soupe', nom: 'Soupe de lentilles', prix: 720, reste: 12 },
    { id: 'fattouche', nom: 'Salade fattouche', prix: 980, reste: 0 }] }
};
const CAPACITE = 16;
const POINTS = { 'Cheesecake citron': 2, 'Tarte poire-amande': 2, 'Éclair café': 1, 'Chou praliné': 1 };
const ETATS = { payee: 'À préparer', preparation: 'En préparation', prete: 'Prête' };
const COMMANDES = [
  { n: 41, heure: '12:00', nom: 'Inès', etat: 'prete', lignes: [[2, 'Cheesecake citron'], [1, 'Éclair café']] },
  { n: 42, heure: '12:00', nom: 'Bram', etat: 'prete', lignes: [[4, 'Chou praliné'], [2, 'Tarte poire-amande']] },
  { n: 43, heure: '12:15', nom: 'Léa', etat: 'preparation', lignes: [[1, 'Cheesecake citron'], [2, 'Éclair café']] },
  { n: 44, heure: '12:15', nom: 'Karim', etat: 'preparation', lignes: [[6, 'Éclair café'], [3, 'Tarte poire-amande']] },
  { n: 45, heure: '12:30', nom: 'Noor', etat: 'payee', lignes: [[2, 'Tarte poire-amande']] },
  { n: 46, heure: '12:30', nom: 'Jules', etat: 'payee', lignes: [[3, 'Cheesecake citron'], [1, 'Chou praliné']] },
  { n: 47, heure: '12:45', nom: 'Sofia', etat: 'payee', lignes: [[8, 'Éclair café']] }
];
COMMANDES.forEach((c) => (c.points = c.lignes.reduce((s, [q, p]) => s + q * POINTS[p], 0)));
const CRENEAUX = ['12:00', '12:15', '12:30', '12:45', '13:00'].map((heure) => ({
  heure, pris: COMMANDES.filter((c) => c.heure === heure).reduce((s, c) => s + c.points, 0) }));

const vue = new URLSearchParams(location.search).get('vue') || 'patisserie';
const boutique = BOUTIQUES[vue] || BOUTIQUES.patisserie;
const panier = { ...boutique.panier };
let creneau = '12:30';
const reste = (p) => p.reste === 0 ? 'Épuisé' : p.reste === 1 ? 'Le dernier' : p.reste <= 3 ? `Plus que ${p.reste}` : 'Disponible';
const total = () => boutique.produits.reduce((s, p) => s + (panier[p.id] || 0) * p.prix, 0);
const nombre = () => Object.values(panier).reduce((a, b) => a + b, 0);
const quantite = (p) => p.reste === 0 ? '' : panier[p.id]
  ? `<div class="pas"><button data-moins="${p.id}" aria-label="Retirer un ${p.nom}">−</button><b>${panier[p.id]}</b><button data-plus="${p.id}" aria-label="Ajouter un ${p.nom}" ${panier[p.id] >= p.reste ? 'disabled' : ''}>+</button></div>`
  : `<button class="plus" data-plus="${p.id}" aria-label="Ajouter ${p.nom}">+</button>`;

function demarrer(client, commercant) {
  document.documentElement.dataset.vue = vue;
  const dessiner = () => (document.body.innerHTML = vue === 'commercant' ? commercant() : client());
  document.body.addEventListener('click', (e) => {
    const b = e.target.closest('button'); if (!b) return;
    if (b.dataset.plus) panier[b.dataset.plus] = (panier[b.dataset.plus] || 0) + 1;
    else if (b.dataset.moins) panier[b.dataset.moins]--;
    else if (b.dataset.heure) creneau = b.dataset.heure;
    else return;
    const cle = Object.entries(b.dataset)[0];
    dessiner();
    document.querySelector(`[data-${cle[0]}="${cle[1]}"]`)?.focus();
  });
  dessiner();
}
