<nav x-data="{ open: false }" class="bg-white border-b border-gray-200 sticky top-0 z-40 shadow-sm">
    <!-- Primary Navigation Menu -->
    <div class="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8">
        <div class="flex justify-between h-16">
            <div class="flex items-center">
                <!-- Logo -->
                <div class="shrink-0 flex items-center space-x-3">
                    <a href="{{ route('dashboard') }}" class="flex items-center space-x-2">
                        <div class="w-10 h-10 rounded-lg bg-indigo-600 flex items-center justify-center text-white font-black text-xl shadow">
                            DAU
                        </div>
                        <span class="font-bold text-gray-800 text-base hidden sm:inline-block">Thi Trắc Nghiệm</span>
                    </a>
                </div>

                @php
                    $user = Auth::user();
                    $role = $user->role ?? 'student';
                @endphp

                <!-- Navigation Links by Role -->
                <div class="hidden space-x-6 sm:-my-px sm:ml-8 sm:flex text-sm font-medium">
                    <!-- 1. GIẢNG VIÊN -->
                    @if($role === 'teacher')
                        <x-nav-link :href="route('teacher.dashboard')" :active="request()->routeIs('teacher.dashboard')">
                            📊 {{ __('Dashboard') }}
                        </x-nav-link>
                        <x-nav-link :href="route('questions.index')" :active="request()->routeIs('questions.*')">
                            📚 {{ __('Ngân hàng câu hỏi') }}
                        </x-nav-link>
                        <x-nav-link :href="route('exams.index')" :active="request()->routeIs('exams.*')">
                            📝 {{ __('Đề thi của tôi') }}
                        </x-nav-link>

                    <!-- 2. PHÒNG QUẢN LÝ -->
                    @elseif($role === 'manager')
                        <x-nav-link :href="route('manager.dashboard')" :active="request()->routeIs('manager.dashboard')">
                            📊 {{ __('Tổng quan') }}
                        </x-nav-link>
                        <x-nav-link :href="route('manager.exams.index')" :active="request()->routeIs('manager.exams.*')">
                            📋 {{ __('Duyệt đề thi') }}
                        </x-nav-link>
                        <x-nav-link :href="route('manager.approved_exams')" :active="request()->routeIs('manager.approved_exams')">
                            🗂️ {{ __('Kho đề đã duyệt') }}
                        </x-nav-link>

                    <!-- 3. PHÒNG KHẢO THÍ -->
                    @elseif($role === 'examination')
                        <x-nav-link :href="route('examination.dashboard')" :active="request()->routeIs('examination.dashboard')">
                            📊 {{ __('Bàn làm việc') }}
                        </x-nav-link>
                        <x-nav-link :href="route('examination.periods.index')" :active="request()->routeIs('examination.periods.*')">
                            🗓️ {{ __('Kỳ thi') }}
                        </x-nav-link>
                        <x-nav-link :href="route('examination.rooms.index')" :active="request()->routeIs('examination.rooms.*')">
                            🏢 {{ __('Phòng thi') }}
                        </x-nav-link>
                        <x-nav-link :href="route('examination.sessions.index')" :active="request()->routeIs('examination.sessions.*')">
                            ⏰ {{ __('Ca thi & Xếp phòng') }}
                        </x-nav-link>

                    <!-- 4. KHOA -->
                    @elseif($role === 'faculty')
                        <x-nav-link :href="route('faculty.dashboard')" :active="request()->routeIs('faculty.dashboard')">
                            📊 {{ __('Dashboard Khoa') }}
                        </x-nav-link>
                        <x-nav-link :href="route('faculty.sessions.index')" :active="request()->routeIs('faculty.sessions.*')">
                            📅 {{ __('Lịch ca thi') }}
                        </x-nav-link>
                        <x-nav-link :href="route('faculty.teachers.schedules')" :active="request()->routeIs('faculty.teachers.*')">
                            👨‍🏫 {{ __('Lịch coi thi Giảng viên') }}
                        </x-nav-link>

                    <!-- 5. GIÁM SÁT THI -->
                    @elseif($role === 'invigilator')
                        <x-nav-link :href="route('invigilator.dashboard')" :active="request()->routeIs('invigilator.dashboard')">
                            📊 {{ __('Dashboard Giám sát') }}
                        </x-nav-link>
                        <x-nav-link :href="route('invigilator.sessions.index')" :active="request()->routeIs('invigilator.sessions.*')">
                            👁️ {{ __('Ca thi được phân công') }}
                        </x-nav-link>

                    <!-- 6. SINH VIÊN -->
                    @elseif($role === 'student')
                        <x-nav-link :href="route('student.dashboard')" :active="request()->routeIs('student.dashboard')">
                            🏠 {{ __('Trang chủ Sinh viên') }}
                        </x-nav-link>

                    <!-- 7. PHÒNG ĐÀO TẠO -->
                    @elseif($role === 'training')
                        <x-nav-link :href="route('training.dashboard')" :active="request()->routeIs('training.dashboard')">
                            📊 {{ __('Dashboard Đào tạo') }}
                        </x-nav-link>
                        <x-nav-link :href="route('training.sessions.index')" :active="request()->routeIs('training.sessions.*')">
                            📈 {{ __('Điểm thi & Thống kê') }}
                        </x-nav-link>
                        <x-nav-link :href="route('training.regrades.index')" :active="request()->routeIs('training.regrades.*')">
                            📑 {{ __('Xử lý phúc khảo') }}
                        </x-nav-link>

                    <!-- 8. ADMIN HỆ THỐNG -->
                    @elseif($role === 'admin')
                        <x-nav-link :href="route('admin.dashboard')" :active="request()->routeIs('admin.dashboard')">
                            ⚙️ {{ __('Dashboard Admin') }}
                        </x-nav-link>
                        <x-nav-link :href="route('users.index')" :active="request()->routeIs('users.*')">
                            👥 {{ __('Tài khoản') }}
                        </x-nav-link>
                        <x-nav-link :href="route('faculties.index')" :active="request()->routeIs('faculties.*')">
                            🏛️ {{ __('Khoa') }}
                        </x-nav-link>
                        <x-nav-link :href="route('majors.index')" :active="request()->routeIs('majors.*')">
                            🎓 {{ __('Ngành') }}
                        </x-nav-link>
                        <x-nav-link :href="route('subjects.index')" :active="request()->routeIs('subjects.*')">
                            📖 {{ __('Môn học') }}
                        </x-nav-link>
                        <x-nav-link :href="route('admin.logs.index')" :active="request()->routeIs('admin.logs.*')">
                            📜 {{ __('Nhật ký log') }}
                        </x-nav-link>
                        <x-nav-link :href="route('admin.system.index')" :active="request()->routeIs('admin.system.*')">
                            🛡️ {{ __('Hệ thống & Backup') }}
                        </x-nav-link>
                    @endif
                </div>
            </div>

            <!-- Settings Dropdown & User Role Badge -->
            <div class="hidden sm:flex sm:items-center sm:ml-6 space-x-3">
                <!-- Role Tag -->
                <span class="inline-flex items-center px-2.5 py-0.5 rounded-full text-xs font-semibold 
                    @if($role === 'admin') bg-purple-100 text-purple-800
                    @elseif($role === 'teacher') bg-green-100 text-green-800
                    @elseif($role === 'manager') bg-amber-100 text-amber-800
                    @elseif($role === 'examination') bg-blue-100 text-blue-800
                    @elseif($role === 'faculty') bg-indigo-100 text-indigo-800
                    @elseif($role === 'invigilator') bg-pink-100 text-pink-800
                    @elseif($role === 'training') bg-teal-100 text-teal-800
                    @else bg-gray-100 text-gray-800
                    @endif">
                    {{ $user->role_name }}
                </span>

                <x-dropdown align="right" width="48">
                    <x-slot name="trigger">
                        <button class="inline-flex items-center px-3 py-2 border border-gray-200 text-sm leading-4 font-medium rounded-md text-gray-700 bg-white hover:text-gray-900 hover:bg-gray-50 focus:outline-none transition ease-in-out duration-150">
                            <div>{{ $user->name }}</div>
                            <div class="ml-1">
                                <svg class="fill-current h-4 w-4" xmlns="http://www.w3.org/2000/svg" viewBox="0 0 20 20">
                                    <path fill-rule="evenodd" d="M5.293 7.293a1 1 0 011.414 0L10 10.586l3.293-3.293a1 1 0 111.414 1.414l-4 4a1 1 0 01-1.414 0l-4-4a1 1 0 010-1.414z" clip-rule="evenodd" />
                                </svg>
                            </div>
                        </button>
                    </x-slot>

                    <x-slot name="content">
                        <div class="px-4 py-2 border-b text-xs text-gray-500">
                            <div>{{ $user->email }}</div>
                            @if($user->code)
                                <div class="font-mono text-gray-400 mt-0.5">Mã: {{ $user->code }}</div>
                            @endif
                        </div>

                        <x-dropdown-link :href="route('profile.edit')">
                            {{ __('Thông tin cá nhân') }}
                        </x-dropdown-link>

                        <!-- Authentication -->
                        <form method="POST" action="{{ route('logout') }}">
                            @csrf
                            <x-dropdown-link :href="route('logout')"
                                    onclick="event.preventDefault(); this.closest('form').submit();" class="text-red-600 hover:text-red-800">
                                {{ __('Đăng xuất') }}
                            </x-dropdown-link>
                        </form>
                    </x-slot>
                </x-dropdown>
            </div>

            <!-- Hamburger -->
            <div class="-mr-2 flex items-center sm:hidden">
                <button @click="open = ! open" class="inline-flex items-center justify-center p-2 rounded-md text-gray-400 hover:text-gray-500 hover:bg-gray-100 focus:outline-none">
                    <svg class="h-6 w-6" stroke="currentColor" fill="none" viewBox="0 0 24 24">
                        <path :class="{'hidden': open, 'inline-flex': ! open }" class="inline-flex" stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M4 6h16M4 12h16M4 18h16" />
                        <path :class="{'hidden': ! open, 'inline-flex': open }" class="hidden" stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M6 18L18 6M6 6l12 12" />
                    </svg>
                </button>
            </div>
        </div>
    </div>

    <!-- Responsive Navigation Menu (Mobile) -->
    <div :class="{'block': open, 'hidden': ! open}" class="hidden sm:hidden border-b border-gray-200 bg-white">
        <div class="pt-2 pb-3 space-y-1">
            <x-responsive-nav-link :href="route($user->dashboard_route)" :active="request()->routeIs($user->dashboard_route)">
                {{ __('Dashboard') }}
            </x-responsive-nav-link>

            @if($role === 'teacher')
                <x-responsive-nav-link :href="route('questions.index')">{{ __('Ngân hàng câu hỏi') }}</x-responsive-nav-link>
                <x-responsive-nav-link :href="route('exams.index')">{{ __('Đề thi của tôi') }}</x-responsive-nav-link>
            @elseif($role === 'manager')
                <x-responsive-nav-link :href="route('manager.exams.index')">{{ __('Duyệt đề thi') }}</x-responsive-nav-link>
                <x-responsive-nav-link :href="route('manager.approved_exams')">{{ __('Kho đề đã duyệt') }}</x-responsive-nav-link>
            @elseif($role === 'examination')
                <x-responsive-nav-link :href="route('examination.periods.index')">{{ __('Kỳ thi') }}</x-responsive-nav-link>
                <x-responsive-nav-link :href="route('examination.rooms.index')">{{ __('Phòng thi') }}</x-responsive-nav-link>
                <x-responsive-nav-link :href="route('examination.sessions.index')">{{ __('Ca thi & Xếp phòng') }}</x-responsive-nav-link>
            @elseif($role === 'faculty')
                <x-responsive-nav-link :href="route('faculty.sessions.index')">{{ __('Lịch ca thi') }}</x-responsive-nav-link>
                <x-responsive-nav-link :href="route('faculty.teachers.schedules')">{{ __('Lịch coi thi Giảng viên') }}</x-responsive-nav-link>
            @elseif($role === 'invigilator')
                <x-responsive-nav-link :href="route('invigilator.sessions.index')">{{ __('Ca thi được phân công') }}</x-responsive-nav-link>
            @elseif($role === 'training')
                <x-responsive-nav-link :href="route('training.sessions.index')">{{ __('Điểm thi & Thống kê') }}</x-responsive-nav-link>
                <x-responsive-nav-link :href="route('training.regrades.index')">{{ __('Xử lý phúc khảo') }}</x-responsive-nav-link>
            @elseif($role === 'admin')
                <x-responsive-nav-link :href="route('users.index')">{{ __('Tài khoản') }}</x-responsive-nav-link>
                <x-responsive-nav-link :href="route('faculties.index')">{{ __('Khoa') }}</x-responsive-nav-link>
                <x-responsive-nav-link :href="route('majors.index')">{{ __('Ngành') }}</x-responsive-nav-link>
                <x-responsive-nav-link :href="route('subjects.index')">{{ __('Môn học') }}</x-responsive-nav-link>
                <x-responsive-nav-link :href="route('admin.logs.index')">{{ __('Nhật ký log') }}</x-responsive-nav-link>
                <x-responsive-nav-link :href="route('admin.system.index')">{{ __('Hệ thống & Backup') }}</x-responsive-nav-link>
            @endif
        </div>

        <div class="pt-4 pb-3 border-t border-gray-200 px-4">
            <div class="font-medium text-base text-gray-800">{{ $user->name }}</div>
            <div class="font-medium text-sm text-gray-500">{{ $user->email }} ({{ $user->role_name }})</div>
            <div class="mt-3 space-y-1">
                <x-responsive-nav-link :href="route('profile.edit')">{{ __('Thông tin cá nhân') }}</x-responsive-nav-link>
                <form method="POST" action="{{ route('logout') }}">
                    @csrf
                    <x-responsive-nav-link :href="route('logout')" onclick="event.preventDefault(); this.closest('form').submit();" class="text-red-600">
                        {{ __('Đăng xuất') }}
                    </x-responsive-nav-link>
                </form>
            </div>
        </div>
    </div>
</nav>
