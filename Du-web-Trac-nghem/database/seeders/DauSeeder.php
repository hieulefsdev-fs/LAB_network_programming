<?php

namespace Database\Seeders;

use Illuminate\Database\Console\Seeds\WithoutModelEvents;
use Illuminate\Database\Seeder;

class DauSeeder extends Seeder
{
    /**
     * Run the database seeds.
     *
     * @return void
     */
    public function run()
    {
        $faculties = [
            'CNTT' => ['name' => 'Khoa Công nghệ thông tin', 'majors' => [
                'IT' => ['name' => 'Công nghệ thông tin', 'subjects' => [
                    'IT101' => 'Nhập môn Lập trình',
                    'IT102' => 'Cấu trúc dữ liệu và giải thuật',
                    'IT103' => 'Cơ sở dữ liệu',
                    'IT104' => 'Lập trình Web'
                ]],
                'SE' => ['name' => 'Kỹ thuật phần mềm', 'subjects' => [
                    'SE201' => 'Kiến trúc phần mềm',
                    'SE202' => 'Đảm bảo chất lượng phần mềm'
                ]]
            ]],
            'KT' => ['name' => 'Khoa Kiến trúc', 'majors' => [
                'AR' => ['name' => 'Kiến trúc', 'subjects' => [
                    'AR101' => 'Nguyên lý thiết kế kiến trúc',
                    'AR102' => 'Lịch sử kiến trúc thế giới'
                ]],
                'UR' => ['name' => 'Quy hoạch vùng và đô thị', 'subjects' => [
                    'UR201' => 'Đồ án Quy hoạch đô thị'
                ]]
            ]],
            'XD' => ['name' => 'Khoa Xây dựng', 'majors' => [
                'CE' => ['name' => 'Kỹ thuật xây dựng', 'subjects' => [
                    'CE101' => 'Sức bền vật liệu',
                    'CE102' => 'Cơ học kết cấu'
                ]]
            ]],
            'KTKT' => ['name' => 'Khoa Kinh tế', 'majors' => [
                'BA' => ['name' => 'Quản trị kinh doanh', 'subjects' => [
                    'BA101' => 'Kinh tế vi mô',
                    'BA102' => 'Quản trị học'
                ]]
            ]],
            'NN' => ['name' => 'Khoa Ngoại ngữ', 'majors' => [
                'EN' => ['name' => 'Ngôn ngữ Anh', 'subjects' => [
                    'EN101' => 'Tiếng Anh giao tiếp',
                    'EN102' => 'Tiếng Anh chuyên ngành'
                ]]
            ]]
        ];

        foreach ($faculties as $fCode => $fData) {
            $faculty = \App\Models\Faculty::firstOrCreate(
                ['code' => $fCode],
                ['name' => $fData['name']]
            );

            foreach ($fData['majors'] as $mCode => $mData) {
                $major = \App\Models\Major::firstOrCreate(
                    ['code' => $mCode],
                    ['name' => $mData['name'], 'faculty_id' => $faculty->id]
                );

                foreach ($mData['subjects'] as $sCode => $sName) {
                    \App\Models\Subject::firstOrCreate(
                        ['code' => $sCode],
                        ['name' => $sName, 'major_id' => $major->id, 'credits' => rand(2, 4), 'description' => 'Môn học chuyên ngành']
                    );
                }
            }
        }
    }
}
