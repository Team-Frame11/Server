UPDATE report
SET image_url = replace(image_url,
                        'https://image.dgsw-ix.com/',
                        'https://files.dgsw-ix.com/')
WHERE image_url LIKE 'https://image.dgsw-ix.com/%';

UPDATE animals
SET photourl = replace(photourl,
                       'https://image.dgsw-ix.com/',
                       'https://files.dgsw-ix.com/')
WHERE photourl LIKE 'https://image.dgsw-ix.com/%';