UPDATE report
SET image_url = replace(image_url,
                        'https://images.dgsw-ix.com`/',
                        'https://files.dgsw-ix.com/')
WHERE image_url LIKE 'https://images.dgsw-ix.com`/%';

UPDATE animals
SET photourl = replace(photourl,
                       'https://images.dgsw-ix.com`/',
                       'https://files.dgsw-ix.com/')
WHERE photourl LIKE 'https://images.dgsw-ix.com`/%';