-- V17__insert_medicaments_demo.sql
-- Données de démonstration pour le référentiel des médicaments.

INSERT INTO medicament (
    uuid,
    entreprise_uuid,
    nom,
    forme_galenique,
    record_status,
    created_at,
    updated_at,
    version
)
VALUES
    (
        'a1111111-1111-4111-8111-111111111111',
        '2929822a-d8ee-490b-9fd6-38e7c129d97b',
        'Paracétamol 100 mg',
        'Comprimé',
        'ACTIVE',
        CURRENT_TIMESTAMP,
        CURRENT_TIMESTAMP,
        0
    ),
    (
        'a2222222-2222-4222-8222-222222222222',
        '2929822a-d8ee-490b-9fd6-38e7c129d97b',
        'Paracétamol 500 mg',
        'Comprimé',
        'ACTIVE',
        CURRENT_TIMESTAMP,
        CURRENT_TIMESTAMP,
        0
    ),
    (
        'a3333333-3333-4333-8333-333333333333',
        '2929822a-d8ee-490b-9fd6-38e7c129d97b',
        'Paracétamol 100 mg/5 ml',
        'Sirop',
        'ACTIVE',
        CURRENT_TIMESTAMP,
        CURRENT_TIMESTAMP,
        0
    ),
    (
        'a4444444-4444-4444-8444-444444444444',
        '2929822a-d8ee-490b-9fd6-38e7c129d97b',
        'Ibuprofène 100 mg/5 ml',
        'Suspension buvable',
        'ACTIVE',
        CURRENT_TIMESTAMP,
        CURRENT_TIMESTAMP,
        0
    ),
    (
        'a5555555-5555-4555-8555-555555555555',
        '2929822a-d8ee-490b-9fd6-38e7c129d97b',
        'Amoxicilline 250 mg/5 ml',
        'Suspension buvable',
        'ACTIVE',
        CURRENT_TIMESTAMP,
        CURRENT_TIMESTAMP,
        0
    ),
    (
        'a6666666-6666-4666-8666-666666666666',
        '2929822a-d8ee-490b-9fd6-38e7c129d97b',
        'Amoxicilline 500 mg',
        'Gélule',
        'ACTIVE',
        CURRENT_TIMESTAMP,
        CURRENT_TIMESTAMP,
        0
    ),
    (
        'a7777777-7777-4777-8777-777777777777',
        '2929822a-d8ee-490b-9fd6-38e7c129d97b',
        'Céfixime 100 mg/5 ml',
        'Suspension buvable',
        'ACTIVE',
        CURRENT_TIMESTAMP,
        CURRENT_TIMESTAMP,
        0
    ),
    (
        'a8888888-8888-4888-8888-888888888888',
        '2929822a-d8ee-490b-9fd6-38e7c129d97b',
        'Cotrimoxazole 240 mg/5 ml',
        'Suspension buvable',
        'ACTIVE',
        CURRENT_TIMESTAMP,
        CURRENT_TIMESTAMP,
        0
    ),
    (
        'a9999999-9999-4999-8999-999999999999',
        '2929822a-d8ee-490b-9fd6-38e7c129d97b',
        'Zinc 20 mg',
        'Comprimé',
        'ACTIVE',
        CURRENT_TIMESTAMP,
        CURRENT_TIMESTAMP,
        0
    ),
    (
        'aaaaaaa1-aaaa-4aaa-8aaa-aaaaaaaaaaa1',
        '2929822a-d8ee-490b-9fd6-38e7c129d97b',
        'Vitamine D 1000 UI',
        'Gouttes buvables',
        'ACTIVE',
        CURRENT_TIMESTAMP,
        CURRENT_TIMESTAMP,
        0
    );