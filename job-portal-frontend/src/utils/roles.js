export const ROLES = {
  CANDIDATE: "ROLE_CANDIDATE",
  RECRUITER: "ROLE_RECRUITER",
  ADMIN: "ROLE_ADMIN",
};

const HOME = {
  [ROLES.CANDIDATE]: "/candidate",
  [ROLES.RECRUITER]: "/recruiter",
  [ROLES.ADMIN]: "/admin",
};

const LABELS = {
  [ROLES.CANDIDATE]: "Candidate",
  [ROLES.RECRUITER]: "Recruiter",
  [ROLES.ADMIN]: "Admin",
};

export const homePathFor = (role) => HOME[role] ?? "/jobs";
export const roleLabel = (role) => LABELS[role] ?? role;