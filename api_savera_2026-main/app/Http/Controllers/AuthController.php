<?php

namespace App\Http\Controllers;

use App\Models\Company;
use App\Models\Department;
use App\Models\Employee;
use App\Models\User;
use Illuminate\Http\Request;
use Illuminate\Support\Facades\Hash;
use Illuminate\Support\Str;
use Throwable;

class AuthController extends Controller
{
    public function register(Request $request)
    {
        $data = $request->validate([
            'name' => 'required|string',
            'email' => 'required|string|unique:users,email',
            'password' => 'required|string|confirmed|min:6'
        ]);

        $user = User::create($data);
        $token = $user->createToken('auth_token')->plainTextToken;

        return response([
            'user' => $user,
            'token' => $token
        ]);
    }

    public function login(Request $request)
    {
        try {
            $data = $request->validate([
                'email' => 'nullable|string',
                'username' => 'nullable|string',
                'password' => 'required|string|min:5'
            ]);

            $identity = trim((string) ($data['email'] ?? $data['username'] ?? ''));
            if ($identity === '') {
                return response([
                    'message' => 'Username or email is required',
                ], 422);
            }

            $identityLower = Str::lower($identity);

            $user = User::query()
                ->whereRaw('LOWER(email) = ?', [$identityLower])
                ->orWhereRaw('LOWER(name) = ?', [$identityLower])
                ->first();
            if (!$user || !Hash::check($data['password'], $user->password)) {
                return response([
                    'message' => 'Incorrect username or password'
                ], 401);
            }

            $token = $user->createToken('auth_token')->plainTextToken;
            $profileContext = $this->resolveLoginProfileContext($request, $user->id);

            return response([
                'user' => $user,
                'token' => $token,
                'company_code' => $profileContext['company_code'],
                'department_name' => $profileContext['department_name'],
                'employee' => $profileContext['employee'],
            ]);
        } catch (Throwable $e) {
            return response()->json([
                'message' => $e->getMessage(),
                'errors' => method_exists($e, 'errors') ? $e->errors() : [],
            ], 500);
        }
        
    }

    /**
     * @return array{company_code: ?string, department_name: ?string, employee: ?array<string, mixed>}
     */
    private function resolveLoginProfileContext(Request $request, int $userId): array
    {
        $user = User::query()->find($userId);

        $employee = Employee::query()
            ->select(['id', 'code', 'fullname', 'department_id', 'mess_id', 'device_id', 'company_id', 'user_id', 'photo', 'job', 'status'])
            ->where('user_id', $userId)
            ->whereNotNull('company_id')
            ->orderByDesc('id')
            ->first();

        if (! $employee && $user) {
            $lookupName = Str::lower(trim((string) $user->name));
            $lookupEmail = Str::lower(trim((string) $user->email));

            $employee = Employee::query()
                ->select(['id', 'code', 'fullname', 'department_id', 'mess_id', 'device_id', 'company_id', 'user_id', 'photo', 'job', 'status'])
                ->whereNull('user_id')
                ->whereNotNull('company_id')
                ->where(function ($inner) use ($lookupName, $lookupEmail) {
                    if ($lookupName !== '') {
                        $inner->orWhereRaw('LOWER(code) = ?', [$lookupName]);
                        $inner->orWhereRaw('LOWER(fullname) = ?', [$lookupName]);
                    }

                    if ($lookupEmail !== '') {
                        $inner->orWhereRaw('LOWER(email) = ?', [$lookupEmail]);
                    }
                })
                ->orderByDesc('id')
                ->first();

            if ($employee) {
                Employee::query()
                    ->whereKey($employee->id)
                    ->whereNull('user_id')
                    ->update(['user_id' => $userId]);
                $employee->user_id = $userId;
            }
        }

        if ($employee) {
            $companyCode = Company::query()
                ->whereKey($employee->company_id)
                ->value('code');
            $departmentName = Department::query()
                ->whereKey($employee->department_id)
                ->value('name');

            $employeePayload = $employee->toArray();
            $employeePayload['department_name'] = $departmentName;

            return [
                'company_code' => $companyCode,
                'department_name' => $departmentName,
                'employee' => $employeePayload,
            ];
        }

        $headerCode = trim((string) $request->header('company', ''));
        if ($headerCode !== '' && Company::query()->where('code', $headerCode)->exists()) {
            return [
                'company_code' => $headerCode,
                'department_name' => null,
                'employee' => null,
            ];
        }

        return [
            'company_code' => null,
            'department_name' => null,
            'employee' => null,
        ];
    }

    public function logout(Request $request)
    {
        $request->user()->tokens()->delete();

        return response([
            'message' => 'User logged out'
        ]);
    }

    public function changePassword(Request $request)
    {
        $request->validate([
            'old_password' => 'required|string|min:6',
            'new_password' => 'required|string|confirmed|min:6'
        ]);

        if (!Hash::check($request->old_password, $request->user()->password)) {
            return response([
                'message' => 'Old password doesn\'t match'
            ], 401);
        }

        User::whereId($request->user()->id)->update([
            'password' => Hash::make($request->new_password)
        ]);

        return response([
            'message' => 'Password changed successfully'
        ]);
    }
}
