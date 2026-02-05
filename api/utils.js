import bcrypt from 'bcrypt'
import jwt from 'jsonwebtoken';

export async function hashPassword(password) {
    const saltRounds = 12;
    try {
        const salt = await bcrypt.genSalt(saltRounds);
        const hashedPassword = await bcrypt.hash(password, salt);
        return hashedPassword;
    } catch (error) {
        throw error;
    }
};

export function authenticateToken(req, res, next) {
    const authScheme = req.headers.authorization?.split(" ")[0]
    const token = req.headers.authorization?.split(" ")[1]

    if (!token || authScheme !== "Bearer") {
        return res.status(400).json({ message: "Token missing" })
    }

    try {
        const payload = jwt.verify(token, process.env.JWT_SECRET)
        req.user_id = payload.user_id
        next()
    } catch (err) {
        res.status(403).json({ message: "Invalid or expired token" })
    }
}