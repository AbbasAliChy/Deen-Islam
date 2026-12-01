-- Deen Islam — Seed Data (sample)
-- Full Quran/Hadith data should be imported via script (see docs/ROADMAP.md)

INSERT INTO public.app_config(key, value) VALUES
  ('app_version', '1.0.0'),
  ('maintenance_mode', 'false'),
  ('force_update', 'false')
ON CONFLICT (key) DO NOTHING;

INSERT INTO public.surahs(id, name_ar, name_bn, name_en, revelation_type, total_ayahs) VALUES
  (1, 'الفاتحة', 'আল-ফাতিহা', 'Al-Fatihah', 'মাক্কী', 7),
  (2, 'البقرة', 'আল-বাকারা', 'Al-Baqarah', 'মাদানী', 286),
  (112, 'الإخلاص', 'আল-ইখলাস', 'Al-Ikhlas', 'মাক্কী', 3),
  (113, 'الفلق', 'আল-ফালাক', 'Al-Falaq', 'মাক্কী', 5),
  (114, 'الناس', 'আন-নাস', 'An-Nas', 'মাক্কী', 6)
ON CONFLICT (id) DO NOTHING;

INSERT INTO public.ayahs(surah_id, ayah_number, arabic_text, bangla_translation, english_translation) VALUES
  (1, 1, 'بِسْمِ ٱللَّهِ ٱلرَّحْمَٰنِ ٱلرَّحِيمِ', 'পরম করুণাময়, পরম দয়ালু আল্লাহর নামে শুরু করছি।', 'In the name of Allah, the Most Gracious, the Most Merciful.'),
  (1, 2, 'ٱلْحَمْدُ لِلَّهِ رَبِّ ٱلْعَٰلَمِينَ', 'সমস্ত প্রশংসা আল্লাহর, যিনি সকল সৃষ্টির রব।', 'All praise is due to Allah, Lord of the worlds.'),
  (1, 3, 'ٱلرَّحْمَٰنِ ٱلرَّحِيمِ', 'পরম করুণাময়, পরম দয়ালু।', 'The Most Gracious, the Most Merciful.'),
  (1, 4, 'مَـٰلِكِ يَوْمِ ٱلدِّينِ', 'বিচার দিবসের মালিক।', 'Master of the Day of Judgment.'),
  (1, 5, 'إِيَّاكَ نَعْبُدُ وَإِيَّاكَ نَسْتَعِينُ', 'আমরা শুধু তোমারই ইবাদত করি এবং শুধু তোমারই সাহায্য চাই।', 'You alone we worship, and You alone we ask for help.'),
  (1, 6, 'ٱهْدِنَا ٱلصِّرَٰطَ ٱلْمُسْتَقِيمَ', 'আমাদের সরল পথে পরিচালিত করো।', 'Guide us to the straight path.'),
  (1, 7, 'صِرَٰطَ ٱلَّذِينَ أَنْعَمْتَ عَلَيْهِمْ غَيْرِ ٱلْمَغْضُوبِ عَلَيْهِمْ وَلَا ٱلضَّآلِّينَ', 'তাদের পথ, যাদের উপর তুমি অনুগ্রহ করেছ; তাদের পথ নয় যাদের উপর গজব নেমেছে, আর না তাদের পথ যারা পথভ্রষ্ট হয়েছে।', 'The path of those You have blessed — not those who earned Your anger, nor those who went astray.')
ON CONFLICT (surah_id, ayah_number) DO NOTHING;

INSERT INTO public.hadith_books(slug, name_bn, name_en, total_hadiths) VALUES
  ('bukhari', 'সহীহ বুখারী', 'Sahih al-Bukhari', 7563),
  ('muslim', 'সহীহ মুসলিম', 'Sahih Muslim', 7500),
  ('riyadus-salihin', 'রিয়াযুস সালিহীন', 'Riyadus Salihin', 1896)
ON CONFLICT (slug) DO NOTHING;

INSERT INTO public.duas(category, title_bn, title_en, arabic_text, bangla_translation, reference) VALUES
  ('সকালের দোয়া', 'সকালের যিকর', 'Morning Adhkar', 'أَصْبَحْنَا وَأَصْبَحَ الْمُلْكُ لِلَّهِ', 'আমরা সকালে উপনীত হয়েছি এবং সকল রাজত্ব আল্লাহর জন্য।', 'মুসলিম ২৭২৩'),
  ('রাতের দোয়া', 'রাতের যিকর', 'Evening Adhkar', 'أَمْسَيْنَا وَأَمْسَى الْمُلْكُ لِلَّهِ', 'আমরা সন্ধ্যায় উপনীত হয়েছি এবং সকল রাজত্ব আল্লাহর জন্য।', 'মুসলিম ২৭২৩'),
  ('খাওয়ার আগে', 'খাওয়ার আগে দোয়া', 'Before Eating', 'بِسْمِ اللَّهِ', 'আল্লাহর নামে শুরু করছি।', 'আবু দাউদ ৩৮৫০'),
  ('খাওয়ার পরে', 'খাওয়ার পরে দোয়া', 'After Eating', 'الْحَمْدُ لِلَّهِ', 'সকল প্রশংসা আল্লাহর জন্য।', 'বুখারী ৫৪৫৮');
