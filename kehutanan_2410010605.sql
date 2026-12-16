-- phpMyAdmin SQL Dump
-- version 5.2.1
-- https://www.phpmyadmin.net/
--
-- Host: 127.0.0.1
-- Generation Time: Dec 15, 2026 at 11:08 AM
-- Server version: 10.4.32-MariaDB
-- PHP Version: 8.2.12

SET SQL_MODE = "NO_AUTO_VALUE_ON_ZERO";
START TRANSACTION;
SET time_zone = "+00:00";


/*!40101 SET @OLD_CHARACTER_SET_CLIENT=@@CHARACTER_SET_CLIENT */;
/*!40101 SET @OLD_CHARACTER_SET_RESULTS=@@CHARACTER_SET_RESULTS */;
/*!40101 SET @OLD_COLLATION_CONNECTION=@@COLLATION_CONNECTION */;
/*!40101 SET NAMES utf8mb4 */;

--
-- Database: `kehutanan_2410010605`
--

-- --------------------------------------------------------

--
-- Table structure for table `bdh`
--

CREATE TABLE `bdh` (
  `id_bdh` bigint(20) UNSIGNED NOT NULL,
  `nama_bdh` varchar(255) NOT NULL,
  `kepala_bdh` varchar(255) NOT NULL,
  `luas_bdh` double(8,2) NOT NULL,
  `id_user` bigint(20) UNSIGNED DEFAULT NULL,
  `created_at` timestamp NULL DEFAULT current_timestamp(),
  `updated_at` timestamp NULL DEFAULT current_timestamp() ON UPDATE current_timestamp()
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

--
-- Dumping data for table `bdh`
--

INSERT INTO `bdh` (`id_bdh`, `nama_bdh`, `kepala_bdh`, `luas_bdh`, `id_user`, `created_at`, `updated_at`) VALUES
(1, 'Bantul', 'Mas Dani', 456.85, 1, '2026-12-15 10:08:17', '2026-12-15 10:08:17'),
(2, 'Gunung Kidul', 'Mas Camavinga', 987.85, 1, '2026-12-15 10:08:17', '2026-12-15 10:08:17'),
(3, 'Kulonprogo', 'Mas Ronal', 321.85, 1, '2026-12-15 10:08:17', '2026-12-15 10:08:17'),
(4, 'Sleman', 'Mas Tutu', 789.85, 1, '2026-12-15 10:08:17', '2026-12-15 10:08:17'),
(5, 'Wonosari', 'Mas Pendu', 654.85, 1, '2026-12-15 10:08:17', '2026-12-15 10:08:17');

-- --------------------------------------------------------

--
-- Table structure for table `data_tegak`
--

CREATE TABLE `data_tegak` (
  `id_tgk` bigint(20) UNSIGNED NOT NULL,
  `id_PU` bigint(20) UNSIGNED NOT NULL,
  `no_pohon` int(11) NOT NULL,
  `j_pohon_kcl` varchar(255) DEFAULT NULL,
  `id_hhk` bigint(20) UNSIGNED DEFAULT NULL,
  `id_hhbk` bigint(20) UNSIGNED DEFAULT NULL,
  `keliling` double(8,2) NOT NULL,
  `tinggi` double(8,2) NOT NULL,
  `id_user` bigint(20) UNSIGNED DEFAULT NULL,
  `created_at` timestamp NULL DEFAULT current_timestamp(),
  `updated_at` timestamp NULL DEFAULT current_timestamp() ON UPDATE current_timestamp()
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

--
-- Dumping data for table `data_tegak`
--

INSERT INTO `data_tegak` (`id_tgk`, `id_PU`, `no_pohon`, `j_pohon_kcl`, `id_hhk`, `id_hhbk`, `keliling`, `tinggi`, `id_user`, `created_at`, `updated_at`) VALUES
(1, 1, 1, 'Jati Muda', 3, NULL, 75.00, 18.50, 1, '2026-12-15 10:08:17', '2026-12-15 10:08:17'),
(2, 2, 1, 'Jati Muda', 3, NULL, 68.00, 16.00, 1, '2026-12-15 10:08:17', '2026-12-15 10:08:17'),
(3, 3, 1, 'Jati Muda', 3, NULL, 92.00, 22.00, 1, '2026-12-15 10:08:17', '2026-12-15 10:08:17');

-- --------------------------------------------------------

--
-- Table structure for table `data_utama`
--

CREATE TABLE `data_utama` (
  `id_PU` bigint(20) UNSIGNED NOT NULL,
  `tanggal` date NOT NULL,
  `id_ptk` bigint(20) UNSIGNED NOT NULL,
  `no_PU` int(11) NOT NULL,
  `koor_x` double NOT NULL,
  `koor_y` double NOT NULL,
  `luas_PU` double NOT NULL,
  `tanam_sela` varchar(255) DEFAULT NULL,
  `tahun_tanam` int(11) DEFAULT NULL,
  `jarak_tanam` varchar(255) DEFAULT NULL,
  `umur_tgk` int(11) DEFAULT NULL,
  `keadaan_kes` varchar(255) DEFAULT NULL,
  `kerataan_tgk` varchar(255) DEFAULT NULL,
  `kemurnian` varchar(255) DEFAULT NULL,
  `bentuk_lap` varchar(255) DEFAULT NULL,
  `derajat_lereng` double(8,2) DEFAULT NULL,
  `arah_lereng` varchar(255) DEFAULT NULL,
  `kemiringan_lap` varchar(255) DEFAULT NULL,
  `jns_tanah` varchar(255) DEFAULT NULL,
  `tin_karang` double(8,2) DEFAULT NULL,
  `keadaan` varchar(255) DEFAULT NULL,
  `jns_batu` varchar(255) DEFAULT NULL,
  `jns_humus` varchar(255) DEFAULT NULL,
  `penemuan` varchar(255) DEFAULT NULL,
  `erosi` varchar(255) DEFAULT NULL,
  `tinggi_tempat` double(8,2) DEFAULT NULL,
  `id_user` bigint(20) UNSIGNED DEFAULT NULL,
  `created_at` timestamp NULL DEFAULT current_timestamp(),
  `updated_at` timestamp NULL DEFAULT current_timestamp() ON UPDATE current_timestamp()
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

--
-- Dumping data for table `data_utama`
--

INSERT INTO `data_utama` (`id_PU`, `tanggal`, `id_ptk`, `no_PU`, `koor_x`, `koor_y`, `luas_PU`, `tanam_sela`, `tahun_tanam`, `jarak_tanam`, `umur_tgk`, `keadaan_kes`, `kerataan_tgk`, `kemurnian`, `bentuk_lap`, `derajat_lereng`, `arah_lereng`, `kemiringan_lap`, `jns_tanah`, `tin_karang`, `keadaan`, `jns_batu`, `jns_humus`, `penemuan`, `erosi`, `tinggi_tempat`, `id_user`, `created_at`, `updated_at`) VALUES
(1, '2023-10-06', 4, 1, -93.096734, 70.0542324, 0.1, 'Palawija', 1995, '3x1 m', 28, 'Baik', 'Rata', 'Murni', 'Dataran', 5.00, 'Utara', 'Datar', 'Latosol', 1.50, 'Mantap', 'Sedikit Berbatu', 'Berhumus', 'Aman', 'Tidak Ada', 250.00, 1, '2026-12-15 10:08:17', '2026-12-15 10:08:17'),
(2, '2023-10-06', 5, 4, -93.096734, 70.0542324, 0.1, 'Jagung', 1998, '3x1 m', 25, 'Baik', 'Agak Rata', 'Murni', 'Lereng', 10.00, 'Timur', 'Landai', 'Grumosol', 2.00, 'Mantap', 'Agak Berbatu', 'Berhumus', 'Aman', 'Ringan', 310.00, 1, '2026-12-15 10:08:17', '2026-12-15 10:08:17'),
(3, '2023-10-06', 6, 7, -93.096734, 70.0542324, 0.1, 'Ketela', 1990, '3x2 m', 33, 'Baik', 'Rata', 'Murni', 'Dataran', 4.00, 'Selatan', 'Datar', 'Regosol', 1.00, 'Mantap', 'Sedikit Berbatu', 'Kaya Humus', 'Aman', 'Tidak Ada', 195.00, 1, '2026-12-15 10:08:17', '2026-12-15 10:08:17');

-- --------------------------------------------------------

--
-- Table structure for table `failed_jobs`
--

CREATE TABLE `failed_jobs` (
  `id` bigint(20) UNSIGNED NOT NULL,
  `uuid` varchar(255) NOT NULL,
  `connection` text NOT NULL,
  `queue` text NOT NULL,
  `payload` longtext NOT NULL,
  `exception` longtext NOT NULL,
  `failed_at` timestamp NOT NULL DEFAULT current_timestamp()
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- --------------------------------------------------------

--
-- Table structure for table `hhbk`
--

CREATE TABLE `hhbk` (
  `id_hhbk` bigint(20) UNSIGNED NOT NULL,
  `jenis_tgk` varchar(255) NOT NULL,
  `id_user` bigint(20) UNSIGNED DEFAULT NULL,
  `created_at` timestamp NULL DEFAULT current_timestamp(),
  `updated_at` timestamp NULL DEFAULT current_timestamp() ON UPDATE current_timestamp()
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

--
-- Dumping data for table `hhbk`
--

INSERT INTO `hhbk` (`id_hhbk`, `jenis_tgk`, `id_user`, `created_at`, `updated_at`) VALUES
(1, 'Wisata Alam', 1, '2026-12-15 10:08:17', '2026-12-15 10:08:17'),
(2, 'Sumber Air', 1, '2026-12-15 10:08:17', '2026-12-15 10:08:17'),
(3, 'Minyak Kayu Putih', 1, '2026-12-15 10:08:17', '2026-12-15 10:08:17');

-- --------------------------------------------------------

--
-- Table structure for table `hhk`
--

CREATE TABLE `hhk` (
  `id_hhk` bigint(20) UNSIGNED NOT NULL,
  `jenis_tgk` varchar(255) NOT NULL,
  `f_koreksi` double(8,2) NOT NULL,
  `id_user` bigint(20) UNSIGNED DEFAULT NULL,
  `created_at` timestamp NULL DEFAULT current_timestamp(),
  `updated_at` timestamp NULL DEFAULT current_timestamp() ON UPDATE current_timestamp()
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

--
-- Dumping data for table `hhk`
--

INSERT INTO `hhk` (`id_hhk`, `jenis_tgk`, `f_koreksi`, `id_user`, `created_at`, `updated_at`) VALUES
(1, 'Akasia', 0.60, 1, '2026-12-15 10:08:17', '2026-12-15 10:08:17'),
(2, 'Eucalyptus', 0.60, 1, '2026-12-15 10:08:17', '2026-12-15 10:08:17'),
(3, 'Jati', 0.70, 1, '2026-12-15 10:08:17', '2026-12-15 10:08:17'),
(4, 'Kayu Putih', 0.60, 1, '2026-12-15 10:08:17', '2026-12-15 10:08:17'),
(5, 'Mahoni', 0.60, 1, '2026-12-15 10:08:17', '2026-12-15 10:08:17');

-- --------------------------------------------------------

--
-- Table structure for table `izin_kelola`
--

CREATE TABLE `izin_kelola` (
  `id_izin` bigint(20) UNSIGNED NOT NULL,
  `nama_kelompok` varchar(255) NOT NULL,
  `no_sk` varchar(255) NOT NULL,
  `id_ptk` bigint(20) UNSIGNED NOT NULL,
  `luas_izin` double(8,2) NOT NULL,
  `id_user` bigint(20) UNSIGNED DEFAULT NULL,
  `created_at` timestamp NULL DEFAULT current_timestamp(),
  `updated_at` timestamp NULL DEFAULT current_timestamp() ON UPDATE current_timestamp()
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

--
-- Dumping data for table `izin_kelola`
--

INSERT INTO `izin_kelola` (`id_izin`, `nama_kelompok`, `no_sk`, `id_ptk`, `luas_izin`, `id_user`, `created_at`, `updated_at`) VALUES
(1, 'KTH Wanagama Lestari', 'SK.102/KPH-YK/2023', 4, 15.50, 1, '2026-12-15 10:08:17', '2026-12-15 10:08:17');

-- --------------------------------------------------------

--
-- Table structure for table `luas_hutan`
--

CREATE TABLE `luas_hutan` (
  `id_luas` bigint(20) UNSIGNED NOT NULL,
  `luas_lindung` double(8,2) NOT NULL,
  `luas_produksi` double(8,2) NOT NULL,
  `id_user` bigint(20) UNSIGNED DEFAULT NULL,
  `created_at` timestamp NULL DEFAULT current_timestamp(),
  `updated_at` timestamp NULL DEFAULT current_timestamp() ON UPDATE current_timestamp()
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

--
-- Dumping data for table `luas_hutan`
--

INSERT INTO `luas_hutan` (`id_luas`, `luas_lindung`, `luas_produksi`, `id_user`, `created_at`, `updated_at`) VALUES
(1, 1250.50, 1340.75, 1, '2026-12-15 10:08:17', '2026-12-15 10:08:17');

-- --------------------------------------------------------

--
-- Table structure for table `migrations`
--

CREATE TABLE `migrations` (
  `id` int(10) UNSIGNED NOT NULL,
  `migration` varchar(255) NOT NULL,
  `batch` int(11) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- --------------------------------------------------------

--
-- Table structure for table `password_reset_tokens`
--

CREATE TABLE `password_reset_tokens` (
  `email` varchar(255) NOT NULL,
  `token` varchar(255) NOT NULL,
  `created_at` timestamp NULL DEFAULT current_timestamp()
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- --------------------------------------------------------

--
-- Table structure for table `personal_access_tokens`
--

CREATE TABLE `personal_access_tokens` (
  `id` bigint(20) UNSIGNED NOT NULL,
  `tokenable_type` varchar(255) NOT NULL,
  `tokenable_id` bigint(20) UNSIGNED NOT NULL,
  `name` varchar(255) NOT NULL,
  `token` varchar(64) NOT NULL,
  `abilities` text DEFAULT NULL,
  `last_used_at` timestamp NULL DEFAULT NULL,
  `expires_at` timestamp NULL DEFAULT NULL,
  `created_at` timestamp NULL DEFAULT current_timestamp(),
  `updated_at` timestamp NULL DEFAULT current_timestamp() ON UPDATE current_timestamp()
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- --------------------------------------------------------

--
-- Table structure for table `petak`
--

CREATE TABLE `petak` (
  `id_ptk` bigint(20) UNSIGNED NOT NULL,
  `nomor_ptk` int(11) NOT NULL,
  `luas_ptk` double(8,2) NOT NULL,
  `potensi_ptk` varchar(255) DEFAULT NULL,
  `id_hhbk` bigint(20) UNSIGNED DEFAULT NULL,
  `id_rph` bigint(20) UNSIGNED NOT NULL,
  `id_hhk` bigint(20) UNSIGNED DEFAULT NULL,
  `id_user` bigint(20) UNSIGNED DEFAULT NULL,
  `created_at` timestamp NULL DEFAULT current_timestamp(),
  `updated_at` timestamp NULL DEFAULT current_timestamp() ON UPDATE current_timestamp()
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

--
-- Dumping data for table `petak`
--

INSERT INTO `petak` (`id_ptk`, `nomor_ptk`, `luas_ptk`, `potensi_ptk`, `id_hhbk`, `id_rph`, `id_hhk`, `id_user`, `created_at`, `updated_at`) VALUES
(1, 2, 25.00, 'Wisata Alam', 1, 1, 3, 1, '2026-12-15 10:08:17', '2026-12-15 10:08:17'),
(2, 11, 30.50, 'Kayu Putih', 3, 2, 4, 1, '2026-12-15 10:08:17', '2026-12-15 10:08:17'),
(3, 14, 40.00, 'Sumber Air', 2, 5, 3, 1, '2026-12-15 10:08:17', '2026-12-15 10:08:17'),
(4, 8, 35.00, 'Kayu Jati', NULL, 4, 3, 1, '2026-12-15 10:08:17', '2026-12-15 10:08:17'),
(5, 7, 28.00, 'Kayu Jati', NULL, 4, 3, 1, '2026-12-15 10:08:17', '2026-12-15 10:08:17'),
(6, 10, 32.00, 'Kayu Jati', NULL, 3, 3, 1, '2026-12-15 10:08:17', '2026-12-15 10:08:17');

-- --------------------------------------------------------

--
-- Table structure for table `pnbp`
--

CREATE TABLE `pnbp` (
  `id_pnbp` bigint(20) UNSIGNED NOT NULL,
  `tahun_pnbp` varchar(255) NOT NULL,
  `nominal_pnbp` bigint(20) NOT NULL,
  `id_user` bigint(20) UNSIGNED DEFAULT NULL,
  `created_at` timestamp NULL DEFAULT current_timestamp(),
  `updated_at` timestamp NULL DEFAULT current_timestamp() ON UPDATE current_timestamp()
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

--
-- Dumping data for table `pnbp`
--

INSERT INTO `pnbp` (`id_pnbp`, `tahun_pnbp`, `nominal_pnbp`, `id_user`, `created_at`, `updated_at`) VALUES
(1, '2023', 150000000, 1, '2026-12-15 10:08:17', '2026-12-15 10:08:17'),
(2, '2024', 185000000, 1, '2026-12-15 10:08:17', '2026-12-15 10:08:17');

-- --------------------------------------------------------

--
-- Table structure for table `produksi`
--

CREATE TABLE `produksi` (
  `id_prod` bigint(20) UNSIGNED NOT NULL,
  `id_hhk` bigint(20) UNSIGNED DEFAULT NULL,
  `id_hhbk` bigint(20) UNSIGNED DEFAULT NULL,
  `id_ptk` bigint(20) UNSIGNED NOT NULL,
  `berat_volume` varchar(255) NOT NULL,
  `id_user` bigint(20) UNSIGNED DEFAULT NULL,
  `created_at` timestamp NULL DEFAULT current_timestamp(),
  `updated_at` timestamp NULL DEFAULT current_timestamp() ON UPDATE current_timestamp()
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

--
-- Dumping data for table `produksi`
--

INSERT INTO `produksi` (`id_prod`, `id_hhk`, `id_hhbk`, `id_ptk`, `berat_volume`, `id_user`, `created_at`, `updated_at`) VALUES
(1, NULL, 1, 1, '2 ton', 1, '2026-12-15 10:08:17', '2026-12-15 10:08:17'),
(2, 4, NULL, 2, '20 m3', 1, '2026-12-15 10:08:17', '2026-12-15 10:08:17'),
(3, NULL, 2, 3, '20 ton', 1, '2026-12-15 10:08:17', '2026-12-15 10:08:17');

-- --------------------------------------------------------

--
-- Table structure for table `rph`
--

CREATE TABLE `rph` (
  `id_rph` bigint(20) UNSIGNED NOT NULL,
  `nama_rph` varchar(255) NOT NULL,
  `kepala_rph` varchar(255) NOT NULL,
  `luas_rph` double(8,2) NOT NULL,
  `id_bdh` bigint(20) UNSIGNED NOT NULL,
  `id_user` bigint(20) UNSIGNED DEFAULT NULL,
  `created_at` timestamp NULL DEFAULT current_timestamp(),
  `updated_at` timestamp NULL DEFAULT current_timestamp() ON UPDATE current_timestamp()
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

--
-- Dumping data for table `rph`
--

INSERT INTO `rph` (`id_rph`, `nama_rph`, `kepala_rph`, `luas_rph`, `id_bdh`, `id_user`, `created_at`, `updated_at`) VALUES
(1, 'Ngaglik', 'Bpk. Hendra', 120.50, 1, 1, '2026-12-15 10:08:17', '2026-12-15 10:08:17'),
(2, 'Gowok', 'Bpk. Surya', 110.00, 3, 1, '2026-12-15 10:08:17', '2026-12-15 10:08:17'),
(3, 'Kasihan', 'Bpk. Budi', 150.25, 3, 1, '2026-12-15 10:08:17', '2026-12-15 10:08:17'),
(4, 'Pogung', 'Bpk. Joko', 210.00, 5, 1, '2026-12-15 10:08:17', '2026-12-15 10:08:17'),
(5, 'Seturan', 'Bpk. Anton', 180.00, 5, 1, '2026-12-15 10:08:17', '2026-12-15 10:08:17');

-- --------------------------------------------------------

--
-- Table structure for table `rusak_hilang`
--

CREATE TABLE `rusak_hilang` (
  `id_rusak` bigint(20) UNSIGNED NOT NULL,
  `jns_rusak` varchar(255) NOT NULL,
  `tgl_input` date NOT NULL,
  `tgl_rusak` date NOT NULL,
  `id_ptk` bigint(20) UNSIGNED NOT NULL,
  `koor_x` double NOT NULL,
  `koor_y` double NOT NULL,
  `keterangan` varchar(255) DEFAULT NULL,
  `id_pohon` bigint(20) UNSIGNED DEFAULT NULL,
  `foto` longblob DEFAULT NULL,
  `id_user` bigint(20) UNSIGNED DEFAULT NULL,
  `created_at` timestamp NULL DEFAULT current_timestamp(),
  `updated_at` timestamp NULL DEFAULT current_timestamp() ON UPDATE current_timestamp()
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

--
-- Dumping data for table `rusak_hilang`
--

INSERT INTO `rusak_hilang` (`id_rusak`, `jns_rusak`, `tgl_input`, `tgl_rusak`, `id_ptk`, `koor_x`, `koor_y`, `keterangan`, `id_pohon`, `foto`, `id_user`, `created_at`, `updated_at`) VALUES
(1, 'Pohon Tumbang Angin Kencang', '2023-10-07', '2023-10-06', 4, -93.096734, 70.0542324, 'Tumbang akibat cuaca ekstrem', 1, NULL, 1, '2026-12-15 10:08:17', '2026-12-15 10:08:17');

-- --------------------------------------------------------

--
-- Table structure for table `users`
--

CREATE TABLE `users` (
  `id` bigint(20) UNSIGNED NOT NULL,
  `name` varchar(255) NOT NULL,
  `username` varchar(255) NOT NULL,
  `password` varchar(255) NOT NULL,
  `hak_user` enum('admin','user') NOT NULL DEFAULT 'user',
  `remember_token` varchar(100) DEFAULT NULL,
  `id_user` bigint(20) UNSIGNED DEFAULT NULL,
  `created_at` timestamp NULL DEFAULT current_timestamp(),
  `updated_at` timestamp NULL DEFAULT current_timestamp() ON UPDATE current_timestamp()
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

--
-- Dumping data for table `users`
--

INSERT INTO `users` (`id`, `name`, `username`, `password`, `hak_user`, `remember_token`, `id_user`, `created_at`, `updated_at`) VALUES
(1, 'Administrator SIKPH', 'admin', 'admin123', 'admin', NULL, NULL, '2026-12-15 10:08:17', '2026-12-15 10:08:17'),
(2, 'Staf Pengelola KPH', 'pengelola', 'user123', 'user', NULL, NULL, '2026-12-15 10:08:17', '2026-12-15 10:08:17');

--
-- Indexes for dumped tables
--

--
-- Indexes for table `bdh`
--
ALTER TABLE `bdh`
  ADD PRIMARY KEY (`id_bdh`),
  ADD KEY `fk_bdh_user` (`id_user`);

--
-- Indexes for table `data_tegak`
--
ALTER TABLE `data_tegak`
  ADD PRIMARY KEY (`id_tgk`),
  ADD KEY `fk_dt_pu` (`id_PU`),
  ADD KEY `fk_dt_hhk` (`id_hhk`),
  ADD KEY `fk_dt_hhbk` (`id_hhbk`),
  ADD KEY `fk_dt_user` (`id_user`);

--
-- Indexes for table `data_utama`
--
ALTER TABLE `data_utama`
  ADD PRIMARY KEY (`id_PU`),
  ADD KEY `fk_du_petak` (`id_ptk`),
  ADD KEY `fk_du_user` (`id_user`);

--
-- Indexes for table `failed_jobs`
--
ALTER TABLE `failed_jobs`
  ADD PRIMARY KEY (`id`),
  ADD UNIQUE KEY `failed_jobs_uuid_unique` (`uuid`);

--
-- Indexes for table `hhbk`
--
ALTER TABLE `hhbk`
  ADD PRIMARY KEY (`id_hhbk`),
  ADD KEY `fk_hhbk_user` (`id_user`);

--
-- Indexes for table `hhk`
--
ALTER TABLE `hhk`
  ADD PRIMARY KEY (`id_hhk`),
  ADD KEY `fk_hhk_user` (`id_user`);

--
-- Indexes for table `izin_kelola`
--
ALTER TABLE `izin_kelola`
  ADD PRIMARY KEY (`id_izin`),
  ADD KEY `fk_izin_petak` (`id_ptk`),
  ADD KEY `fk_izin_user` (`id_user`);

--
-- Indexes for table `luas_hutan`
--
ALTER TABLE `luas_hutan`
  ADD PRIMARY KEY (`id_luas`),
  ADD KEY `fk_luas_user` (`id_user`);

--
-- Indexes for table `migrations`
--
ALTER TABLE `migrations`
  ADD PRIMARY KEY (`id`);

--
-- Indexes for table `password_reset_tokens`
--
ALTER TABLE `password_reset_tokens`
  ADD PRIMARY KEY (`email`);

--
-- Indexes for table `personal_access_tokens`
--
ALTER TABLE `personal_access_tokens`
  ADD PRIMARY KEY (`id`),
  ADD UNIQUE KEY `personal_access_tokens_token_unique` (`token`);

--
-- Indexes for table `petak`
--
ALTER TABLE `petak`
  ADD PRIMARY KEY (`id_ptk`),
  ADD KEY `fk_petak_rph` (`id_rph`),
  ADD KEY `fk_petak_hhk` (`id_hhk`),
  ADD KEY `fk_petak_hhbk` (`id_hhbk`),
  ADD KEY `fk_petak_user` (`id_user`);

--
-- Indexes for table `pnbp`
--
ALTER TABLE `pnbp`
  ADD PRIMARY KEY (`id_pnbp`),
  ADD KEY `fk_pnbp_user` (`id_user`);

--
-- Indexes for table `produksi`
--
ALTER TABLE `produksi`
  ADD PRIMARY KEY (`id_prod`),
  ADD KEY `fk_prod_hhk` (`id_hhk`),
  ADD KEY `fk_prod_hhbk` (`id_hhbk`),
  ADD KEY `fk_prod_petak` (`id_ptk`),
  ADD KEY `fk_prod_user` (`id_user`);

--
-- Indexes for table `rph`
--
ALTER TABLE `rph`
  ADD PRIMARY KEY (`id_rph`),
  ADD KEY `fk_rph_bdh` (`id_bdh`),
  ADD KEY `fk_rph_user` (`id_user`);

--
-- Indexes for table `rusak_hilang`
--
ALTER TABLE `rusak_hilang`
  ADD PRIMARY KEY (`id_rusak`),
  ADD KEY `fk_rusak_petak` (`id_ptk`),
  ADD KEY `fk_rusak_pohon` (`id_pohon`),
  ADD KEY `fk_rusak_user` (`id_user`);

--
-- Indexes for table `users`
--
ALTER TABLE `users`
  ADD PRIMARY KEY (`id`),
  ADD UNIQUE KEY `users_username_unique` (`username`);

--
-- AUTO_INCREMENT for dumped tables
--

--
-- AUTO_INCREMENT for table `bdh`
--
ALTER TABLE `bdh`
  MODIFY `id_bdh` bigint(20) UNSIGNED NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=6;

--
-- AUTO_INCREMENT for table `data_tegak`
--
ALTER TABLE `data_tegak`
  MODIFY `id_tgk` bigint(20) UNSIGNED NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=4;

--
-- AUTO_INCREMENT for table `data_utama`
--
ALTER TABLE `data_utama`
  MODIFY `id_PU` bigint(20) UNSIGNED NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=4;

--
-- AUTO_INCREMENT for table `failed_jobs`
--
ALTER TABLE `failed_jobs`
  MODIFY `id` bigint(20) UNSIGNED NOT NULL AUTO_INCREMENT;

--
-- AUTO_INCREMENT for table `hhbk`
--
ALTER TABLE `hhbk`
  MODIFY `id_hhbk` bigint(20) UNSIGNED NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=4;

--
-- AUTO_INCREMENT for table `hhk`
--
ALTER TABLE `hhk`
  MODIFY `id_hhk` bigint(20) UNSIGNED NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=6;

--
-- AUTO_INCREMENT for table `izin_kelola`
--
ALTER TABLE `izin_kelola`
  MODIFY `id_izin` bigint(20) UNSIGNED NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=2;

--
-- AUTO_INCREMENT for table `luas_hutan`
--
ALTER TABLE `luas_hutan`
  MODIFY `id_luas` bigint(20) UNSIGNED NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=2;

--
-- AUTO_INCREMENT for table `migrations`
--
ALTER TABLE `migrations`
  MODIFY `id` int(10) UNSIGNED NOT NULL AUTO_INCREMENT;

--
-- AUTO_INCREMENT for table `personal_access_tokens`
--
ALTER TABLE `personal_access_tokens`
  MODIFY `id` bigint(20) UNSIGNED NOT NULL AUTO_INCREMENT;

--
-- AUTO_INCREMENT for table `petak`
--
ALTER TABLE `petak`
  MODIFY `id_ptk` bigint(20) UNSIGNED NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=7;

--
-- AUTO_INCREMENT for table `pnbp`
--
ALTER TABLE `pnbp`
  MODIFY `id_pnbp` bigint(20) UNSIGNED NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=3;

--
-- AUTO_INCREMENT for table `produksi`
--
ALTER TABLE `produksi`
  MODIFY `id_prod` bigint(20) UNSIGNED NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=4;

--
-- AUTO_INCREMENT for table `rph`
--
ALTER TABLE `rph`
  MODIFY `id_rph` bigint(20) UNSIGNED NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=6;

--
-- AUTO_INCREMENT for table `rusak_hilang`
--
ALTER TABLE `rusak_hilang`
  MODIFY `id_rusak` bigint(20) UNSIGNED NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=2;

--
-- AUTO_INCREMENT for table `users`
--
ALTER TABLE `users`
  MODIFY `id` bigint(20) UNSIGNED NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=3;

--
-- Constraints for dumped tables
--

--
-- Constraints for table `bdh`
--
ALTER TABLE `bdh`
  ADD CONSTRAINT `fk_bdh_user` FOREIGN KEY (`id_user`) REFERENCES `users` (`id`) ON DELETE SET NULL ON UPDATE CASCADE;

--
-- Constraints for table `data_tegak`
--
ALTER TABLE `data_tegak`
  ADD CONSTRAINT `fk_dt_hhbk` FOREIGN KEY (`id_hhbk`) REFERENCES `hhbk` (`id_hhbk`) ON DELETE SET NULL ON UPDATE CASCADE,
  ADD CONSTRAINT `fk_dt_hhk` FOREIGN KEY (`id_hhk`) REFERENCES `hhk` (`id_hhk`) ON DELETE SET NULL ON UPDATE CASCADE,
  ADD CONSTRAINT `fk_dt_pu` FOREIGN KEY (`id_PU`) REFERENCES `data_utama` (`id_PU`) ON DELETE CASCADE ON UPDATE CASCADE,
  ADD CONSTRAINT `fk_dt_user` FOREIGN KEY (`id_user`) REFERENCES `users` (`id`) ON DELETE SET NULL ON UPDATE CASCADE;

--
-- Constraints for table `data_utama`
--
ALTER TABLE `data_utama`
  ADD CONSTRAINT `fk_du_petak` FOREIGN KEY (`id_ptk`) REFERENCES `petak` (`id_ptk`) ON DELETE CASCADE ON UPDATE CASCADE,
  ADD CONSTRAINT `fk_du_user` FOREIGN KEY (`id_user`) REFERENCES `users` (`id`) ON DELETE SET NULL ON UPDATE CASCADE;

--
-- Constraints for table `hhbk`
--
ALTER TABLE `hhbk`
  ADD CONSTRAINT `fk_hhbk_user` FOREIGN KEY (`id_user`) REFERENCES `users` (`id`) ON DELETE SET NULL ON UPDATE CASCADE;

--
-- Constraints for table `hhk`
--
ALTER TABLE `hhk`
  ADD CONSTRAINT `fk_hhk_user` FOREIGN KEY (`id_user`) REFERENCES `users` (`id`) ON DELETE SET NULL ON UPDATE CASCADE;

--
-- Constraints for table `izin_kelola`
--
ALTER TABLE `izin_kelola`
  ADD CONSTRAINT `fk_izin_petak` FOREIGN KEY (`id_ptk`) REFERENCES `petak` (`id_ptk`) ON DELETE CASCADE ON UPDATE CASCADE,
  ADD CONSTRAINT `fk_izin_user` FOREIGN KEY (`id_user`) REFERENCES `users` (`id`) ON DELETE SET NULL ON UPDATE CASCADE;

--
-- Constraints for table `luas_hutan`
--
ALTER TABLE `luas_hutan`
  ADD CONSTRAINT `fk_luas_user` FOREIGN KEY (`id_user`) REFERENCES `users` (`id`) ON DELETE SET NULL ON UPDATE CASCADE;

--
-- Constraints for table `petak`
--
ALTER TABLE `petak`
  ADD CONSTRAINT `fk_petak_hhbk` FOREIGN KEY (`id_hhbk`) REFERENCES `hhbk` (`id_hhbk`) ON DELETE SET NULL ON UPDATE CASCADE,
  ADD CONSTRAINT `fk_petak_hhk` FOREIGN KEY (`id_hhk`) REFERENCES `hhk` (`id_hhk`) ON DELETE SET NULL ON UPDATE CASCADE,
  ADD CONSTRAINT `fk_petak_rph` FOREIGN KEY (`id_rph`) REFERENCES `rph` (`id_rph`) ON DELETE CASCADE ON UPDATE CASCADE,
  ADD CONSTRAINT `fk_petak_user` FOREIGN KEY (`id_user`) REFERENCES `users` (`id`) ON DELETE SET NULL ON UPDATE CASCADE;

--
-- Constraints for table `pnbp`
--
ALTER TABLE `pnbp`
  ADD CONSTRAINT `fk_pnbp_user` FOREIGN KEY (`id_user`) REFERENCES `users` (`id`) ON DELETE SET NULL ON UPDATE CASCADE;

--
-- Constraints for table `produksi`
--
ALTER TABLE `produksi`
  ADD CONSTRAINT `fk_prod_hhbk` FOREIGN KEY (`id_hhbk`) REFERENCES `hhbk` (`id_hhbk`) ON DELETE SET NULL ON UPDATE CASCADE,
  ADD CONSTRAINT `fk_prod_hhk` FOREIGN KEY (`id_hhk`) REFERENCES `hhk` (`id_hhk`) ON DELETE SET NULL ON UPDATE CASCADE,
  ADD CONSTRAINT `fk_prod_petak` FOREIGN KEY (`id_ptk`) REFERENCES `petak` (`id_ptk`) ON DELETE CASCADE ON UPDATE CASCADE,
  ADD CONSTRAINT `fk_prod_user` FOREIGN KEY (`id_user`) REFERENCES `users` (`id`) ON DELETE SET NULL ON UPDATE CASCADE;

--
-- Constraints for table `rph`
--
ALTER TABLE `rph`
  ADD CONSTRAINT `fk_rph_bdh` FOREIGN KEY (`id_bdh`) REFERENCES `bdh` (`id_bdh`) ON DELETE CASCADE ON UPDATE CASCADE,
  ADD CONSTRAINT `fk_rph_user` FOREIGN KEY (`id_user`) REFERENCES `users` (`id`) ON DELETE SET NULL ON UPDATE CASCADE;

--
-- Constraints for table `rusak_hilang`
--
ALTER TABLE `rusak_hilang`
  ADD CONSTRAINT `fk_rusak_petak` FOREIGN KEY (`id_ptk`) REFERENCES `petak` (`id_ptk`) ON DELETE CASCADE ON UPDATE CASCADE,
  ADD CONSTRAINT `fk_rusak_pohon` FOREIGN KEY (`id_pohon`) REFERENCES `data_tegak` (`id_tgk`) ON DELETE SET NULL ON UPDATE CASCADE,
  ADD CONSTRAINT `fk_rusak_user` FOREIGN KEY (`id_user`) REFERENCES `users` (`id`) ON DELETE SET NULL ON UPDATE CASCADE;
COMMIT;

/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
