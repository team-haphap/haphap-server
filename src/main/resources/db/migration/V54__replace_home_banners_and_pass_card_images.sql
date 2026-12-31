-- 1. 홈 배너 교체
DELETE FROM banner;

INSERT INTO banner (display_order, image_url, is_active, created_at, updated_at) VALUES
(1, 'https://haphap-images-654801597877-ap-northeast-2-an.s3.ap-northeast-2.amazonaws.com/banners/3dc3ee35-9c09-40f5-b891-37831b2694ba-1_basic.webp', true, NOW(), NOW()),
(2, 'https://haphap-images-654801597877-ap-northeast-2-an.s3.ap-northeast-2.amazonaws.com/banners/e68e3cfa-4b0f-4989-9ee4-a297e557d8bb-2_calendar.webp', true, NOW(), NOW()),
(3, 'https://haphap-images-654801597877-ap-northeast-2-an.s3.ap-northeast-2.amazonaws.com/banners/ac4e8ada-c9ab-4644-aa15-021cffc8d601-3_result.webp', true, NOW(), NOW()),
(4, 'https://haphap-images-654801597877-ap-northeast-2-an.s3.ap-northeast-2.amazonaws.com/banners/3920ae12-d865-422d-819d-9d0891ad79e2-4_pass_card.webp', true, NOW(), NOW());

-- 2. 합격카드 직군별 이미지 교체
UPDATE category SET card_image_url = 'https://haphap-images-654801597877-ap-northeast-2-an.s3.ap-northeast-2.amazonaws.com/pass-cards/8cea3ba9-c121-4bdc-9a7f-30af0589934a-img_pass_sales_blank.webp', updated_at = NOW() WHERE name = '영업';
UPDATE category SET card_image_url = 'https://haphap-images-654801597877-ap-northeast-2-an.s3.ap-northeast-2.amazonaws.com/pass-cards/155138e2-a3de-4b5f-894b-b976f009776e-img_pass_planning_blank.webp', updated_at = NOW() WHERE name = '기획';
UPDATE category SET card_image_url = 'https://haphap-images-654801597877-ap-northeast-2-an.s3.ap-northeast-2.amazonaws.com/pass-cards/91df6c03-7365-48a0-b032-6fcf5b1d6bab-img_pass_HR_blank.webp', updated_at = NOW() WHERE name = '인사';
UPDATE category SET card_image_url = 'https://haphap-images-654801597877-ap-northeast-2-an.s3.ap-northeast-2.amazonaws.com/pass-cards/43088386-ba14-4103-842b-b3ee2411eb08-img_pass_finance_blank.webp', updated_at = NOW() WHERE name = '금융/보험';
UPDATE category SET card_image_url = 'https://haphap-images-654801597877-ap-northeast-2-an.s3.ap-northeast-2.amazonaws.com/pass-cards/63f813b1-8c9f-4374-afa9-6a25ee448783-img_pass_design_blank.webp', updated_at = NOW() WHERE name = '디자인';
UPDATE category SET card_image_url = 'https://haphap-images-654801597877-ap-northeast-2-an.s3.ap-northeast-2.amazonaws.com/pass-cards/95e37b82-8727-44f5-9034-1e1015401041-img_pass_data_blank.webp', updated_at = NOW() WHERE name = '개발/데이터';
