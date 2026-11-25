export const routes = {
    login: "/login",
    register: "/register",
    home: "/",
    activity: "/activity",
    ticket: (ticketNumber) => `/ticket/${ticketNumber}`,
    profile: (username) => `/profile/${username}`,
    profileEdit: "/profile/edit",
};
