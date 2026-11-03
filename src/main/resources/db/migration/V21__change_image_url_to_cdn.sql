UPDATE report
SET image_url = replace(image_url,
                        'https://frame-dev-storage.s3.ap-northeast-2.amazonaws.com/',
                        'https://images.dgsw-ix.com/')
WHERE image_url LIKE 'https://frame-dev-storage.s3.ap-northeast-2.amazonaws.com/%';

UPDATE animals
SET photourl = replace(photourl,
                       'https://frame-dev-storage.s3.ap-northeast-2.amazonaws.com/',
                       'https://images.dgsw-ix.com/')
WHERE photourl LIKE 'https://frame-dev-storage.s3.ap-northeast-2.amazonaws.com/%';