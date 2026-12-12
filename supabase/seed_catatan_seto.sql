-- Data contoh Catatan Akademik untuk akun seto@gmail.com.
-- Jalankan setelah supabase/catatan_schema.sql di Supabase SQL Editor.
-- Skrip ini aman dijalankan berulang dan tidak mengubah data pengguna lain.

do $$
declare
    v_user_id uuid;
    v_mk_id uuid;
    v_pertemuan_id uuid;
begin
    select id
    into v_user_id
    from auth.users
    where lower(email) = lower('seto@gmail.com')
    limit 1;

    if v_user_id is null then
        raise exception 'Akun seto@gmail.com belum terdaftar di Supabase Auth.';
    end if;

    -- Semester 1: Pemrograman Mobile
    select id into v_mk_id
    from public.mata_kuliah
    where user_id = v_user_id
      and semester = 1
      and nama = 'Pemrograman Mobile';

    if v_mk_id is null then
        insert into public.mata_kuliah (user_id, semester, nama)
        values (v_user_id, 1, 'Pemrograman Mobile')
        returning id into v_mk_id;
    end if;

    insert into public.catatan_pertemuan (user_id, mata_kuliah_id, nomor)
    values (v_user_id, v_mk_id, 1)
    on conflict (mata_kuliah_id, nomor) do update
        set user_id = excluded.user_id
    returning id into v_pertemuan_id;

    if not exists (
        select 1 from public.catatan_isi
        where user_id = v_user_id
          and pertemuan_id = v_pertemuan_id
          and judul = 'Pengenalan Jetpack Compose'
    ) then
        insert into public.catatan_isi (user_id, pertemuan_id, judul, isi)
        values (
            v_user_id,
            v_pertemuan_id,
            'Pengenalan Jetpack Compose',
            'Jetpack Compose adalah toolkit modern Android untuk membangun antarmuka secara deklaratif. Komponen utama yang digunakan adalah Composable, Modifier, State, dan Material 3.'
        );
    end if;

    -- Semester 1: Basis Data
    select id into v_mk_id
    from public.mata_kuliah
    where user_id = v_user_id
      and semester = 1
      and nama = 'Basis Data';

    if v_mk_id is null then
        insert into public.mata_kuliah (user_id, semester, nama)
        values (v_user_id, 1, 'Basis Data')
        returning id into v_mk_id;
    end if;

    insert into public.catatan_pertemuan (user_id, mata_kuliah_id, nomor)
    values (v_user_id, v_mk_id, 1)
    on conflict (mata_kuliah_id, nomor) do update
        set user_id = excluded.user_id
    returning id into v_pertemuan_id;

    if not exists (
        select 1 from public.catatan_isi
        where user_id = v_user_id
          and pertemuan_id = v_pertemuan_id
          and judul = 'Konsep Dasar Relational Database'
    ) then
        insert into public.catatan_isi (user_id, pertemuan_id, judul, isi)
        values (
            v_user_id,
            v_pertemuan_id,
            'Konsep Dasar Relational Database',
            'Database relasional menyimpan data dalam tabel yang saling berhubungan. Primary key digunakan sebagai identitas data, sedangkan foreign key digunakan untuk menghubungkan tabel.'
        );
    end if;

    -- Semester 2: Pemrograman Berorientasi Objek
    select id into v_mk_id
    from public.mata_kuliah
    where user_id = v_user_id
      and semester = 2
      and nama = 'Pemrograman Berorientasi Objek';

    if v_mk_id is null then
        insert into public.mata_kuliah (user_id, semester, nama)
        values (v_user_id, 2, 'Pemrograman Berorientasi Objek')
        returning id into v_mk_id;
    end if;

    insert into public.catatan_pertemuan (user_id, mata_kuliah_id, nomor)
    values (v_user_id, v_mk_id, 1)
    on conflict (mata_kuliah_id, nomor) do update
        set user_id = excluded.user_id
    returning id into v_pertemuan_id;

    if not exists (
        select 1 from public.catatan_isi
        where user_id = v_user_id
          and pertemuan_id = v_pertemuan_id
          and judul = 'Konsep Class dan Object'
    ) then
        insert into public.catatan_isi (user_id, pertemuan_id, judul, isi)
        values (
            v_user_id,
            v_pertemuan_id,
            'Konsep Class dan Object',
            'Class merupakan cetak biru objek, sedangkan object adalah instance dari class. Class dapat memiliki property untuk menyimpan data dan method untuk menjalankan perilaku.'
        );
    end if;

    -- Semester 3: Struktur Data
    select id into v_mk_id from public.mata_kuliah
    where user_id = v_user_id and semester = 3 and nama = 'Struktur Data';
    if v_mk_id is null then
        insert into public.mata_kuliah (user_id, semester, nama)
        values (v_user_id, 3, 'Struktur Data') returning id into v_mk_id;
    end if;
    insert into public.catatan_pertemuan (user_id, mata_kuliah_id, nomor)
    values (v_user_id, v_mk_id, 1)
    on conflict (mata_kuliah_id, nomor) do update set user_id = excluded.user_id
    returning id into v_pertemuan_id;
    if not exists (select 1 from public.catatan_isi where user_id = v_user_id and pertemuan_id = v_pertemuan_id and judul = 'Array, Stack, dan Queue') then
        insert into public.catatan_isi (user_id, pertemuan_id, judul, isi)
        values (v_user_id, v_pertemuan_id, 'Array, Stack, dan Queue', 'Array menyimpan data secara berurutan. Stack menggunakan prinsip LIFO, sedangkan Queue menggunakan prinsip FIFO.');
    end if;

    -- Semester 4: Rekayasa Perangkat Lunak
    select id into v_mk_id from public.mata_kuliah
    where user_id = v_user_id and semester = 4 and nama = 'Rekayasa Perangkat Lunak';
    if v_mk_id is null then
        insert into public.mata_kuliah (user_id, semester, nama)
        values (v_user_id, 4, 'Rekayasa Perangkat Lunak') returning id into v_mk_id;
    end if;
    insert into public.catatan_pertemuan (user_id, mata_kuliah_id, nomor)
    values (v_user_id, v_mk_id, 1)
    on conflict (mata_kuliah_id, nomor) do update set user_id = excluded.user_id
    returning id into v_pertemuan_id;
    if not exists (select 1 from public.catatan_isi where user_id = v_user_id and pertemuan_id = v_pertemuan_id and judul = 'Tahapan Pengembangan Perangkat Lunak') then
        insert into public.catatan_isi (user_id, pertemuan_id, judul, isi)
        values (v_user_id, v_pertemuan_id, 'Tahapan Pengembangan Perangkat Lunak', 'Tahapan pengembangan meliputi analisis kebutuhan, perancangan, implementasi, pengujian, dan pemeliharaan sistem.');
    end if;

    -- Semester 5: Pengembangan Aplikasi Mobile
    select id into v_mk_id from public.mata_kuliah
    where user_id = v_user_id and semester = 5 and nama = 'Pengembangan Aplikasi Mobile';
    if v_mk_id is null then
        insert into public.mata_kuliah (user_id, semester, nama)
        values (v_user_id, 5, 'Pengembangan Aplikasi Mobile') returning id into v_mk_id;
    end if;
    insert into public.catatan_pertemuan (user_id, mata_kuliah_id, nomor)
    values (v_user_id, v_mk_id, 1)
    on conflict (mata_kuliah_id, nomor) do update set user_id = excluded.user_id
    returning id into v_pertemuan_id;
    if not exists (select 1 from public.catatan_isi where user_id = v_user_id and pertemuan_id = v_pertemuan_id and judul = 'Arsitektur Aplikasi Android') then
        insert into public.catatan_isi (user_id, pertemuan_id, judul, isi)
        values (v_user_id, v_pertemuan_id, 'Arsitektur Aplikasi Android', 'Arsitektur aplikasi menggunakan pemisahan layer presentation, domain, dan data agar kode mudah dirawat dan diuji.');
    end if;

    -- Semester 6: Kecerdasan Buatan
    select id into v_mk_id from public.mata_kuliah
    where user_id = v_user_id and semester = 6 and nama = 'Kecerdasan Buatan';
    if v_mk_id is null then
        insert into public.mata_kuliah (user_id, semester, nama)
        values (v_user_id, 6, 'Kecerdasan Buatan') returning id into v_mk_id;
    end if;
    insert into public.catatan_pertemuan (user_id, mata_kuliah_id, nomor)
    values (v_user_id, v_mk_id, 1)
    on conflict (mata_kuliah_id, nomor) do update set user_id = excluded.user_id
    returning id into v_pertemuan_id;
    if not exists (select 1 from public.catatan_isi where user_id = v_user_id and pertemuan_id = v_pertemuan_id and judul = 'Pengantar Machine Learning') then
        insert into public.catatan_isi (user_id, pertemuan_id, judul, isi)
        values (v_user_id, v_pertemuan_id, 'Pengantar Machine Learning', 'Machine learning memungkinkan sistem mempelajari pola dari data untuk menghasilkan prediksi atau keputusan.');
    end if;

    -- Semester 7: Manajemen Proyek Teknologi Informasi
    select id into v_mk_id from public.mata_kuliah
    where user_id = v_user_id and semester = 7 and nama = 'Manajemen Proyek Teknologi Informasi';
    if v_mk_id is null then
        insert into public.mata_kuliah (user_id, semester, nama)
        values (v_user_id, 7, 'Manajemen Proyek Teknologi Informasi') returning id into v_mk_id;
    end if;
    insert into public.catatan_pertemuan (user_id, mata_kuliah_id, nomor)
    values (v_user_id, v_mk_id, 1)
    on conflict (mata_kuliah_id, nomor) do update set user_id = excluded.user_id
    returning id into v_pertemuan_id;
    if not exists (select 1 from public.catatan_isi where user_id = v_user_id and pertemuan_id = v_pertemuan_id and judul = 'Perencanaan Proyek') then
        insert into public.catatan_isi (user_id, pertemuan_id, judul, isi)
        values (v_user_id, v_pertemuan_id, 'Perencanaan Proyek', 'Perencanaan proyek mencakup penentuan ruang lingkup, jadwal, pembagian tugas, risiko, dan target penyelesaian.');
    end if;

    -- Semester 8: Skripsi
    select id into v_mk_id from public.mata_kuliah
    where user_id = v_user_id and semester = 8 and nama = 'Skripsi';
    if v_mk_id is null then
        insert into public.mata_kuliah (user_id, semester, nama)
        values (v_user_id, 8, 'Skripsi') returning id into v_mk_id;
    end if;
    insert into public.catatan_pertemuan (user_id, mata_kuliah_id, nomor)
    values (v_user_id, v_mk_id, 1)
    on conflict (mata_kuliah_id, nomor) do update set user_id = excluded.user_id
    returning id into v_pertemuan_id;
    if not exists (select 1 from public.catatan_isi where user_id = v_user_id and pertemuan_id = v_pertemuan_id and judul = 'Rencana Penelitian') then
        insert into public.catatan_isi (user_id, pertemuan_id, judul, isi)
        values (v_user_id, v_pertemuan_id, 'Rencana Penelitian', 'Rencana penelitian berisi latar belakang, rumusan masalah, tujuan, metode penelitian, jadwal, dan target luaran.');
    end if;
end
$$;
