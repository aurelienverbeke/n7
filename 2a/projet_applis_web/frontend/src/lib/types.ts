export interface ParametresCarte {
        couleur: string
        type: "propriete" | "gare" | "service"
        nom: string
        prix: number
        loyers: number[]
        prixMaison: number | null
        prixHotel: number | null
        prixHypotheque: number
}