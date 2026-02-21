package com.lli.config;

import com.lli.model.*;
import com.lli.repository.*;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.Instant;
import java.util.List;
import java.util.Random;

@Configuration
public class DataSeeder {

    @Bean
    CommandLineRunner seedData(UserRepository userRepo, AccountRepository accountRepo,
                               MembershipRepository membershipRepo, NodeRepository nodeRepo,
                               ChannelRepository channelRepo, NodeSnapshotRepository nodeSnapshotRepo,
                               ChannelSnapshotRepository channelSnapshotRepo, PasswordEncoder passwordEncoder) {
        return args -> {
            if (userRepo.count() > 0) return;

            Account account = new Account();
            account.setName("Demo Lightning Corp");
            account = accountRepo.save(account);

            User user = new User();
            user.setEmail("demo@lli.com");
            user.setPassword(passwordEncoder.encode("demo123"));
            user.setFullName("Demo User");
            user = userRepo.save(user);

            Membership membership = new Membership();
            membership.setUser(user);
            membership.setAccount(account);
            membership.setRole(Membership.Role.ACCOUNT_ADMIN);
            membershipRepo.save(membership);

            Node node = new Node();
            node.setPubkey("03e7156ae33b0a208d0744199163177e909e80176e55d97a2f221ede0f934dd9ad");
            node.setName("LightningHub-Main");
            node.setAccount(account);
            node.setAgentTokenHash(passwordEncoder.encode("demo-agent-token"));
            node = nodeRepo.save(node);

            Random rand = new Random(42);
            String[][] channelData = {
                {"800000000000001:0:1", "02778f4a4eb3a2344b9fd8ee72e7ec5f03f803e5f5273e2e1a2af508910cf2b12b", "ACINQ"},
                {"800000000000002:0:1", "03864ef025fde8fb587d989186ce6a4a186895ee44a926bfc370e2c366597a3f8f", "Bitfinex"},
                {"800000000000003:0:1", "024b9a1fa8e006f1e3937f65f66c408e6da8e1ca728ea43222a7381df1cc449605", "OpenNode"},
                {"800000000000004:0:1", "0331f80652fb840239df8dc99205792bba2e559a05469915804c08420230e23c7c", "LNBig"},
                {"800000000000005:0:1", "03abf6f44c355dec0d5aa155bdbdd6e0c8fefe318eff402de65c6eb2e1be55dc3e", "WalletOfSatoshi"},
                {"800000000000006:0:1", "02004c625d622245606a1ea2c1c69cfb4516b703b47945a3647713c05fe4aaeb1c", "Kraken"},
                {"800000000000007:0:1", "03cde60a6323f7122d5178255766e38114b4722ede08f7c9e0c5df9b912cc201d6", "River"},
                {"800000000000008:0:1", "021c97a90a411ff2b10dc2a8e32de2f29d2fa49d41bfbb52bd416e460db0747d0d", "Muun"}
            };

            long totalCapacity = 0, totalLocal = 0, totalRemote = 0;
            long fees7d = 0, fees30d = 0;
            int fwd7d = 0, fwd30d = 0;

            for (String[] cd : channelData) {
                long capacity = (5 + rand.nextInt(20)) * 1_000_000L;
                long local = (long)(capacity * (0.1 + rand.nextDouble() * 0.8));
                long remote = capacity - local;

                Channel ch = new Channel();
                ch.setNode(node);
                ch.setChanId(cd[0]);
                ch.setRemotePubkey(cd[1]);
                ch.setRemoteAlias(cd[2]);
                ch.setCapacity(capacity);
                ch.setActive(rand.nextDouble() > 0.1);
                ch = channelRepo.save(ch);

                int f7d = rand.nextInt(200);
                int f30d = f7d * 3 + rand.nextInt(100);
                long rev7d = f7d * (50 + rand.nextInt(200));
                long rev30d = f30d * (50 + rand.nextInt(200));
                long feeRate = 100 + rand.nextInt(900);

                double imbalance = Math.abs(0.5 - (double) local / capacity) * 2;
                double failRate = rand.nextDouble() * 0.2;

                ChannelSnapshot cs = new ChannelSnapshot();
                cs.setChannel(ch);
                cs.setNode(node);
                cs.setTimestamp(Instant.now());
                cs.setLocalBalance(local);
                cs.setRemoteBalance(remote);
                cs.setCapacity(capacity);
                cs.setForwards7d(f7d);
                cs.setForwards30d(f30d);
                cs.setForwardRevenue7d(rev7d);
                cs.setForwardRevenue30d(rev30d);
                cs.setFeeRatePpm(feeRate);
                cs.setBaseFeeMsat(1000L);
                cs.setImbalanceRatio(imbalance);
                cs.setFailureRate(failRate);
                channelSnapshotRepo.save(cs);

                totalCapacity += capacity;
                totalLocal += local;
                totalRemote += remote;
                fees7d += rev7d;
                fees30d += rev30d;
                fwd7d += f7d;
                fwd30d += f30d;
            }

            NodeSnapshot ns = new NodeSnapshot();
            ns.setNode(node);
            ns.setTimestamp(Instant.now());
            ns.setTotalCapacity(totalCapacity);
            ns.setTotalLocalBalance(totalLocal);
            ns.setTotalRemoteBalance(totalRemote);
            ns.setChannelCount(channelData.length);
            ns.setFeesEarned7d(fees7d);
            ns.setFeesEarned30d(fees30d);
            ns.setForwards7d(fwd7d);
            ns.setForwards30d(fwd30d);
            nodeSnapshotRepo.save(ns);

            System.out.println("Demo data seeded: demo@lli.com / demo123");
        };
    }
}
