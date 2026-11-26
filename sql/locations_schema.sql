-- =====================================================================
-- RentFlow - Module Locations
-- Script SQL du module Locations (compatible avec schema.sql central)
-- La table locations s'appuie sur clients et vehicules déjà créés.
-- =====================================================================
-- NE PAS EXÉCUTER SEUL : exécuter schema.sql central d'abord.
-- =====================================================================

USE rentflow;

-- La table locations est déjà définie dans schema.sql central.
-- Ce fichier contient les requêtes de référence du module.

-- -----------------------------------------------------------------------
-- REQUÊTE D'OVERLAP (chevauchement de période)
-- Détecte les conflits pour un véhicule donné.
-- Convention : intervalle semi-ouvert [date_debut, date_fin)
--   => conflit si date_debut_existante < nouvelle_date_fin
--             AND date_fin_existante   > nouvelle_date_debut
-- Les statuts ANNULEE et TERMINEE ne bloquent pas.
-- -----------------------------------------------------------------------
-- SELECT COUNT(*)
-- FROM locations
-- WHERE vehicule_id         = ?          -- vehicule_id à tester
--   AND date_debut          < ?          -- < nouvelle_date_fin
--   AND date_fin            > ?          -- > nouvelle_date_debut
--   AND statut NOT IN ('ANNULEE', 'TERMINEE')
--   AND id <> ?;                         -- exclure la location en cours de modif

-- -----------------------------------------------------------------------
-- VERROUILLAGE TRANSACTIONNEL (empêche la double réservation simultanée)
-- À exécuter dans une transaction JDBC (autoCommit=false) AVANT l'insert.
-- -----------------------------------------------------------------------
-- SELECT id FROM vehicules WHERE id = ? FOR UPDATE;

-- -----------------------------------------------------------------------
-- CALCUL DU PRIX
-- nbJours  = DATEDIFF(date_fin, date_debut)   -- même convention que ChronoUnit.DAYS
-- prixTotal = prix_journalier * nbJours
-- Exemple : 300 MAD/jour x 4 jours = 1 200 MAD
-- -----------------------------------------------------------------------

-- -----------------------------------------------------------------------
-- INDEX recommandés (déjà dans schema.sql central) :
--   INDEX idx_locations_vehicule_periode (vehicule_id, date_debut, date_fin)
--   INDEX idx_locations_client (client_id)
--   INDEX idx_locations_statut (statut)
-- -----------------------------------------------------------------------

-- -----------------------------------------------------------------------
-- Vérification de cohérence des données de démonstration
-- -----------------------------------------------------------------------
-- Vérifie qu'aucune location active ne se chevauche par véhicule :
SELECT
    a.vehicule_id,
    a.id AS loc_a,
    b.id AS loc_b,
    a.date_debut AS debut_a, a.date_fin AS fin_a,
    b.date_debut AS debut_b, b.date_fin AS fin_b
FROM locations a
JOIN locations b
  ON a.vehicule_id = b.vehicule_id
 AND a.id < b.id
 AND a.date_debut < b.date_fin
 AND a.date_fin   > b.date_debut
 AND a.statut NOT IN ('ANNULEE', 'TERMINEE')
 AND b.statut NOT IN ('ANNULEE', 'TERMINEE');
-- => Doit retourner 0 ligne avec les données de data.sql
